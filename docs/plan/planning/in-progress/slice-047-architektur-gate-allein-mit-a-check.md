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
[LH-FA-20](../../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln),
[LH-FA-01](../../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code),
[LH-RB-03](../../../../spec/lastenheft.md#lh-rb-03--telemetrie-über-otlp);
[ADR-0069](../../adr/0069-a-check-allein-als-architektur-pruefer.md),
[ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md),
[ADR-0001](../../adr/0001-hexagonale-kotlin-module.md),
[ADR-0063](../../adr/0063-gepinnte-werkzeuge-und-testumgebungen.md).

**Berührte Spec-Stellen:**
[`LH-FA-20.a`](../../../../spec/specification.md#lh-fa-20a--architecture-fitness-functions) · `SPEC-022` · `SPEC-057` ·
`SPEC-061` · `SPEC-065` · `SPEC-066` · `SPEC-075` · `SPEC-076` · `SPEC-080` · `SPEC-081` · `SPEC-082` · `SPEC-111` ·
`SPEC-113` · `SPEC-121` · `SPEC-225` · `SPEC-253` · `SPEC-279` · `SPEC-280` · `SPEC-487` · `ARC-035`

**Verantwortlich:** Claude Code auf open-iam-w3 (Zweig `slice-047`)

**Autor:** Claude Code (Planner) auf open-iam-w1. **Datum:** 2026-12-01.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `make architecture-check` prüft allein mit a-check und ohne Gradle, und die neunzehn negativen Beispiele
laufen samt Schlüsselprobe in einem Lauf wieder in jedem `make gates`
([ADR-0069](../../adr/0069-a-check-allein-als-architektur-pruefer.md)).

„Nr.“ ohne weitere Angabe meint in diesem Plan einen Punkt von §Entscheidung dieser ADR, „die ADR“ diese ADR.

**Übergebene Punkte aus `slice-004`.** Dessen Closure-Notiz (§7, Folge-Slices 1 bis 7) hat sieben Befunde aus Review
und Verifikation für diesen Slice reserviert. Mit a-check allein zählen vier, sie stehen in der DoD: F-7, F-8, V-6 und
W-1. F-9, F-10 und V-10 entfallen mit dem Gradle-Teil und stehen unten mit Grund. Nicht zu verwechseln: F1 bis F11
ohne Bindestrich sind die fehlenden Funktionen von a-check aus der
[Abdeckungstabelle](../../adr/belege/0014/a-check-abdeckung/README.md).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Stempel der Beispiele, Gegenlauf, Stichprobe und Verhalten zum Release (Nr. 5), samt dem übernommenen `PASS` mit
  Herkunft gegenüber `SPEC-121` Nr. 2 — `slice-046` nach dem Entwurf 0070, der sie für alle Einheiten entscheidet.
  Bis dahin läuft der Satz ungestempelt in jedem `make gates`, wie Nr. 5 es vorsieht (≈ 1 s).
- F-9 (Regel-IDs für Matrix und abgelaufene Ausnahme allein im Prüfaufbau) — entfällt mit dem Gradle-Teil: Regel-IDs
  vergab die Überführung; nach Nr. 2 ist die Regel eines Befunds der Regelname von a-check.
- F-10 (Obergrenze des Ablaufdatums, Fixtures für eine unvollständige und eine scope-fremde Ausnahme) — entfällt mit
  dem Gradle-Teil: `architecture-check` kennt keine Ausnahme mehr (Nr. 3 f)). Den Ausnahmevertrag nach `SPEC-080`
  samt `ARCH-NEG-06` und den Fällen „unvollständig“ und „scope-fremd“ trägt `slice-005` für `make solid-check` selbst
  (dessen §1 und DoD); die Kopplung steht als Risiko 4.
- V-10 (die nutzende Klasse eines `HEX-05` an der Grenze steht allein in `message`) — entfällt mit dem Gradle-Teil:
  Die Nutzung an der Grenze prüfte der Bytecode; nach der ADR hält sie das Review, und eine Ausnahme, die auf den
  Nutzer zielen müsste, gibt es nicht.
- Ersatz für die akzeptierten Negative aus §Konsequenzen der ADR (Bytecode, Sperrliste statt geschlossener Typliste
  der Typmodule, Treffer in Zeichenketten und umbrochene Namen, JSON und JUnit XML, `HEX-nn` im Bericht, Ausnahmeweg,
  Ausnahmefreiheit nur an zwei Schlüsseln geprüft, Prüfaufbau, Kanten aus Plugins, der Wurzel-Build-Datei und dem
  Versionskatalog) — entschieden; Nr. 1 schließt eigenen Prüfcode für Regeln aus. Die Sensor-Beschreibung nennt sie
  als Grenzen.
- Das Lastenheft — nach Nr. 6 ist die Lesart der Messmethoden Teil der Annahme der ADR; bestätigt die Annahme sie,
  gibt es keine Folgepflicht an das Lastenheft. Liest das Review oder der Operator eine Stelle strenger, geht eine
  eigene, reviewte Änderung am Lastenheft der Annahme voraus — kein Nebenprodukt dieses Slice, und der Start (§4)
  tritt dann nicht ein.
  [`LH-FA-20.a`](../../../../spec/specification.md#lh-fa-20a--architecture-fitness-functions) ist eine Verfeinerung
  in `spec/specification.md` und gehört zur DoD 1.
- Nachzüge an [ADR-0067](../../adr/0067-port-module-und-domain-modelle.md),
  [ADR-0068](../../adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md) und am Entwurf 0070, dazu der
  Vermerk der Teilablösung von [ADR-0001](../../adr/0001-hexagonale-kotlin-module.md) und
  [ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md) im ADR-Index — ein anderer Vorgang:
  Folgepflichten der ADR an den Architect, die ersten vor der Annahme von 0067 und 0068, der Vermerk bei der Annahme
  der ADR. Dieser Slice ändert keine ADR; was offen bleibt, ist Risiko 3.
- Neubewertung von `THR-031` durch den Security Owner (`residualRisk` und `status` nach `SPEC-039`, bei hohem Rest ein
  `RiskAcceptance`-Record nach `SPEC-056` mit Frist nach `SPEC-202` Nr. 4) — eine andere Rolle: Die ADR legt sie dem
  Security Owner nach der Umsetzung auf, getrennt von ihr, und ihre Annahme ist keine Risikoakzeptanz (Nr. 7). Dieser
  Slice liefert die Grundlage (`SEC-26` (a) nach der DoD 1, Beispiel 18), setzt aber kein Restrisiko und nimmt keines
  an; die Freigabeschwelle nach `SPEC-202` Nr. 5 greift erst zum Release (`wave-008-release`).
- Issues an a-check (F1 bis F11, #13 bis #24) und ein neuer Pin in `a-check.mk` — ein anderer Vorgang: Die Issues
  sind angelegt, ein neuer Pin ist ein Re-Evaluierungs-Trigger der ADR. Der Pin bleibt `v0.24.0`.
- `make solid-check`, `make contract-test` und der ABI-Vergleich — die ADR lässt sie unverändert; sie liegen bei
  `slice-005`, `wave-002-ports` und `wave-008-release`.
- Fälle, die Ports und Typen brauchen (`ARCH-NEG-03`, `-04`, `-11`, `-19`, `-20` und der Teil Logik von `-12` nach
  `SPEC-253` Nr. 1 b)), `ARCH-NEG-07`, `HEX-06` und `SPEC-279` Nr. 2 d) — wie in `slice-004`: die Roadmap-Zeilen von
  `wave-002-ports` und `wave-006-adapter`; Logik im Typmodul prüfte auch der Gradle-Teil nicht (Nr. 7). Den Teil
  Zugriff von `ARCH-NEG-12` hält dieser Slice mit Beispiel 18.
- Quelltext der Module unter `blf/`, `iam/` und `referenzanwendung/` — Schicht: Der Slice ändert den Prüfer, nicht den
  Gegenstand. Build-Dateien ändern sich nur, wo das Plugin `openiam.architecture` eingetragen ist (heute die
  Wurzel-Build-Datei). Die Beispiele, auch die je Typmodul (Beispiel 18), liegen über einer Kopie des Baums, nicht im
  Baum. Ein echter Befund auf dem Baum ist eine Rückführung (§4), kein Fix im Slice.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] **Spezifikation folgt der Entscheidung**, als erster Commit des Slice und allein in `spec/specification.md`: die
      Stellen aus §Konsequenzen, Folgepflicht (Spezifikation) der ADR — `SPEC-075`, `SPEC-076` (Einleitung, b), d),
      Satz zu den Regel-IDs),
      [`LH-FA-20.a`](../../../../spec/specification.md#lh-fa-20a--architecture-fitness-functions)
      („Gradle-Modulgraphstruktur“ als Allowlists der Build-Dateien), `SPEC-080`, `SPEC-081`, `SPEC-082`, `SPEC-065`,
      `SPEC-066` (P-03 und P-04), `SPEC-111`, `SPEC-253` Nr. 1 a) und b), `SPEC-279` Nr. 2 bis 5, `SPEC-057` `SEC-26`
      (a) (Orakel: Exit 1 mit einer Befundzeile in der Datei des Typmoduls), `SPEC-113` `THR-031` Anm. 2 (Kanten voll,
      Zugriffe als Sperrliste im Quelltext, mit der Grenze der ADR) und `SPEC-280`. `SPEC-022`, `SPEC-061` und
      `SPEC-121` Nr. 4 bleiben im Wortlaut. `SPEC-082` fasst jedes Beispiel in der Form, die es rot macht, Import,
      ausgeschriebener Name oder Kante der Build-Datei (V-6). Die Nachweis-Spalte von `SPEC-280` folgt `SPEC-082`:
      - in der Zeile von
        [LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung)
        bleibt `ARCH-NEG-06`, jetzt über `make solid-check`;
      - in der Zeile von
        [LH-QA-04](../../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung)
        wird „Bericht des Gates mit `ruleId`“ die Befundzeile;
      - die Zeilen von
        [LH-QA-04](../../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung)
        sowie [LH-QA-15](../../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene) und
        [LH-FA-20](../../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln) nennen die
        Fälle, die `SPEC-082` danach führt, darunter `ARCH-NEG-21` und `ARCH-NEG-22` (F-8);
      - die Zeilen von [LH-FA-01](../../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code)
        (`ARCH-NEG-12`) und [LH-RB-03](../../../../spec/lastenheft.md#lh-rb-03--telemetrie-über-otlp) (`ARCH-NEG-08`)
        bleiben.
- [x] **a-check allein auf dem Baum**
      ([LH-QA-04](../../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
      [LH-QA-15](../../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
      [LH-FA-20](../../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln)):
      `.a-check.yml` trägt Nr. 3 a) bis f) und führt `micrometer-tracing` unter den produktneutralen Teilen von
      Micrometer (W-1). Darin `constructs` mit `match: regex` nach Nr. 3 c): Port-Namen außerhalb der Port-Module; ein
      Paket der zweiten Rolle in einem Modul ohne sie; Import oder ausgeschriebener Name in ein Paket
      `adapter.driving`/`adapter.driven` außerhalb solcher Pakete und der Komposition; je JDK-Paket aus `tech`
      (`java.sql`, `javax.sql`, `javax.naming`, `com.sun.jndi`) ein Muster, Zone die Adapter dieser Technik; die
      Sperrliste der Typmodule nach Nr. 7, Zone die Liste aller übrigen Pfade. Dazu `shapes` mit der Allowlist je
      `build.gradle.kts` eines Moduls (`SPEC-061`) und `mode: exact` auf `settings.gradle.kts` gegen eine eingecheckte
      Sollform-Datei (`expect:`). `tools/repo/architecture-check.sh` ruft kein Gradle; der Exit von a-check ist der
      Exit des Gates, ein Startfehler von Docker (125 bis 127) ist Exit 2, und vor dem Start von a-check ist Exit 2,
      wenn `.a-check.yml` den Schlüssel `allow` auf oberster Ebene oder `markers.ignore_symbols` trägt — `allow`
      innerhalb von `shapes` ist die Allowlist und bleibt. Der Bericht liegt zusätzlich unter
      `build/reports/architecture-check/`. Task, Plugin, Klassen, ArchUnit-Pin und die fünf Regeldateien sind
      entfernt. Jedes Werkzeug beider Skripte steht im Inventar (F-7). Beleg: Grün auf dem Baum; die zwei Proben bei
      der Einführung (§3), je einmal, Ergebnis in §7.
- [x] **Neunzehn Beispiele in einem Lauf, wieder in `make gates`**
      ([LH-QA-15](../../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
      [LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung)):
      `tools/repo/architecture-fixtures.sh` fährt die neunzehn Beispiele aus Nr. 4 in einem a-check-Lauf über eine
      Kopie des Baums — Beispiel 18 mit je einer Datei in jedem Typmodul — und vergleicht die Befundmenge als Ganzes
      mit der erwarteten Menge `pfad:zeile: regel`, jede Zeile mit der Kennung ihres Beispiels. Im selben Lauf ruft es
      das Aufrufskript einmal mit einer Konfiguration, die `allow` auf oberster Ebene trägt, und erwartet Exit 2 vor
      dem Start von a-check (Schlüsselprobe); einen zweiten a-check-Lauf gibt es nicht. Die 48 Fixtures sind entfernt;
      §7 ordnet jede einem Beispiel, einem akzeptierten Negativ der ADR oder einem entfallenen Fall je Variante zu,
      darunter `BYTECODE-JDBC` → 17, `TYPMODUL-JDK` → 18, `BYTECODE-ZWEITE-ROLLE` → 19. `architecture-fixtures` hängt
      wieder an `GATE_CHECKS`, und
      [CO-001](../../carveouts/done/CO-001-architecture-fixtures-ausserhalb-der-gates.md) ist aufgelöst. Beleg: Jede
      der vier Mutationen aus der Fitness Function der ADR macht den Lauf rot. Abgehakt mit benannter Abweichung im
      Beleg (Verifikation V-1): Drei der vier sind rot, „Kante vom Kern zu einer Adapterschicht in `edges`“ bleibt grün;
      an ihrer Stelle die Ersatzmutation `kern` → `iam-app` (rot), §7.
- [x] `make gates` grün. Beleg: Verifikation (Stand `f916b34`); Closure-Lauf (§7).
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review.
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist: `harness/README.md` §Sensors,
      `harness/sensors/architecture-check.md`, `docs/developer/bauen-und-testen.md`.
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
| `spec/specification.md` | update, erster Commit | Folgepflicht (Spezifikation) der ADR; F-8, V-6 |
| `.a-check.yml` | update | Regelquelle des Gates (Nr. 3 a) bis d), f), Nr. 7); W-1 |
| `tools/repo/architecture-settings.gradle.kts` <!-- d-check:ignore (entsteht im Slice) --> | neu | Sollform von `settings.gradle.kts`, zweite Regelquelle (Nr. 3 e)) |
| `tools/repo/architecture-check.sh` | refactor | ohne Gradle (Nr. 2, Nr. 3 f)) |
| `tools/repo/architecture-fixtures.sh`, `tools/repo/architecture/beispiele/` (`baum/`, `erwartet.txt`) <!-- d-check:ignore (entsteht im Slice) --> | refactor, neu | ein Lauf, Schlüsselprobe (Nr. 4) |
| Regeldateien und 48 Fixtures unter `tools/repo/architecture/` | entfernt | was bleibt, steht in `.a-check.yml` |
| `tools/repo/gradle.sh` | update | Befehl `architecture` entfällt mit dem Task |
| `build-logic/` (Klassen unter `…/build/architecture/`, `openiam.architecture.gradle.kts`, ArchUnit in `build.gradle.kts`), Wurzel-`build.gradle.kts` | entfernt, update | Task und Plugin `openiam.architecture`; die Wurzel-Build-Datei trug allein das Plugin |
| `gradle/libs.versions.toml`, `gradle/verification-metadata.xml` | update | ArchUnit-Pin und Prüfsummen |
| `tools/repo/environment-inventory.txt` | update | F-7 (`SPEC-487`) |
| `repo.mk` | update | `architecture-fixtures` in `GATE_CHECKS`, Hilfetexte |
| `harness/README.md`, `harness/sensors/architecture-check.md` | update | Zeile mit der ADR; Grenzen |
| `docs/developer/bauen-und-testen.md` | update | Beschreibung beider Targets |
| CO-001 und `docs/plan/carveouts/README.md` | update, danach `git mv` | Auflösung |

Ansatz:

- **Drei Commits in der Reihenfolge der DoD**, jeder mit grünem `make gates`: Spezifikation, Prüfer, Beispiele. Der
  erste ändert allein `spec/specification.md` und nennt weder ADR noch Slice (AGENTS.md §3.4, Decken-Regel).
- **`SPEC-280` steht in der Folgepflicht der ADR**, mit den Zeilen, die die DoD 1 nennt; F-8 geht darin auf.
  `SEC-26` (a) bekommt das Orakel der ADR; `SEC-57` aus `SPEC-057` nennt `ARCH-NEG-19` und bleibt, solange `SPEC-082`
  diesen Fall für `wave-002-ports` führt.
- **Die Form vor dem Code** (Vorschlag aus der Closure von `slice-004` zu
  `BEO-ALL/waechter-zusage-gilt-am-rand-nicht`): Die Allowlist erkennt eine Kante an ihrer Schreibweise in der
  Build-Datei (`project(":…")`, Koordinate `gruppe:artefakt`, Alias des Versionskatalogs). Der Plan des Laufs nennt die
  Schreibweisen, bevor `.a-check.yml` entsteht; was der Ausdruck nicht sieht, nennt die Sensor-Beschreibung als
  Grenze, neben den akzeptierten Negativen der ADR.
- **Sperrliste der Typmodule** (Nr. 3 c), Nr. 7): die Pakete und Namen aus Nr. 7, in Import, ausgeschriebenem Namen
  und für die gesperrten Namen aus `java.lang` in der Form eines Aufrufs; die Zone ist die Liste aller übrigen Pfade,
  weil eine Zone ein Teilstring des Dateipfads ist und nichts ausschließt. Trifft ein Zoneneintrag den Pfad eines
  Typmoduls, ist die Sperrliste dort still aus — darum je Typmodul eine Datei in Beispiel 18. Jede neue Schicht kommt
  in die Liste; die Sensor-Beschreibung sagt das.
- **Proben bei der Einführung**, je einmal, nicht Teil des Laufs der Beispiele: ein neues Modul in
  `settings.gradle.kts` ohne Änderung der Sollform-Datei ergibt `shape-differs` (Exit 1); ein Zyklus zweier Projekte
  bricht unter `make test` in Gradle ab (Verhalten von Gradle, kein Gate). Beide Ergebnisse stehen in §7.
- **Zuordnung der 48 Fixtures** als Tabelle in §7: je Fixture ein Beispiel aus Nr. 4, ein akzeptiertes Negativ aus
  §Konsequenzen der ADR oder ein Fall je Variante, der dort entfällt (weitere Technik-Klassen, Micrometer,
  Gegenproben, Prüfaufbau). Fest aus der ADR: `BYTECODE-JDBC` → 17, `TYPMODUL-JDK` → 18, `BYTECODE-ZWEITE-ROLLE` → 19;
  `TYPMODUL-JAVA-LANG` → 18 in ausgeschriebener und Aufruf-Form, `Thread` als bloßer Typ ein Negativ;
  `HEX-05-ADAPTER-SCHNITTSTELLE`, `HEX-05-ADAPTER-SCHNITTSTELLE-KERN`, `HEX05-GRENZE-DOMAIN`,
  `HEX05-GRENZE-KOMPOSITION` und ihre Gegenproben → Negativ `HEX-05`. Eine Fixture ohne Zeile ist Risiko 2.
- **Messung** von `make architecture-check` und `make architecture-fixtures` (Wandzeit) auf einem ruhigen Rechner, wie
  die Messung im Kontext der ADR; die Zahl steht in §7.
- **Register bei Closure:** Mit der Überführung entfällt die Grundlage von `BEO-ALL/werkzeugfehler-statt-befund`
  (Exit 2 für einen Befund ohne Zuordnung) und von `BEO-ALL/bestandszahl-ohne-pruefung` (48 Fixtures ohne Zählprüfung;
  die erwartete Menge hält jetzt jedes Beispiel). Die Closure nennt beides.
- **CO-001** bekommt im Slice Verifikation und Geschichte und geht im Slice per reinem `git mv` nach `done/` der
  Carveouts (§5); die zweite Hälfte seines Auflösungs-Triggers, dieser Slice in `done/`, tritt mit der Closure ein.

Fortschreibung des Implementer-Laufs (Schritt 4, vor dem Code; Basis `main` mit `slice-040` und `slice-041`):

- **Commits:** (1) Spezifikation (liegt vor); (2) dieser Plan; (3) Prüfer: `.a-check.yml`, Sollform,
  `architecture-check.sh` ohne Gradle, Inventar; (4) Entfernen von Task, Plugin, Klassen, ArchUnit-Pin,
  Wurzel-Build-Datei und Befehl `architecture` in `gradle.sh`; (5) Beispiele: Skript, Baum, erwartete Menge,
  `GATE_CHECKS`; (6) Entfernen der fünf Regeldateien und der 48 Fixtures; (7) Doku (`harness/README.md` §Sensors,
  Sensor-Beschreibung, Entwickler-Doku); (8) CO-001 Inhalt und Index, (9) reiner `git mv` von CO-001. Auf Vorgabe des
  Operators zieht der Lauf CO-001 schon im Slice nach `done/` (§5): Die Fixtures hängen
  ab Commit (5) wieder an `GATE_CHECKS`, und `make gates` bleibt unter einer Minute — die erste Hälfte des
  Auflösungs-Triggers; die zweite (dieser Slice in `done/`) hält die Closure. `repo.mk` und `harness/README.md` ändern
  sich in je einem abgegrenzten Block bzw. in den eigenen Zeilen, weil `slice-041` dort parallel anhängt.
- **Schreibweisen der Allowlist** (vor `.a-check.yml`): je Build-Datei zwei Anweisungen, `plugins { id("openiam.…") }`
  wörtlich und der `dependencies`-Block als Regex `dependencies\{(\w+\(project\(":(ziel|…)"\)\);?)*\}` mit den Zielen
  der Matrixzeile aus `kanten.txt` (SPEC-107, SPEC-110), in jeder Konfiguration, Teilmenge und Reihenfolge frei.
  Fremdkoordinaten und Katalog-Aliasse stehen wörtlich als weiterer Zweig, heute allein `runtimeOnly(libs.postgresql)`
  in `blf-persistence-postgresql`. Nicht gesehen: Kanten aus Plugins, der Wurzel-Build-Datei, `apply(from = …)` und dem
  Katalog (Negative der ADR); eine Kante in einer Variablen meldet a-check als eigene Anweisung (Probe a3). Die
  Referenzanwendung (Komposition, keine Zeile der Matrizen) bekommt keine Shape.
- **Aufruf:** a-check läuft mit der UID des Aufrufers (`--user`): Der Glob der `shapes` liest auch `build/` unter dem
  Wurzelverzeichnis, und Gradle legt dort Verzeichnisse mit Modus 0700 an; als fremder Nutzer endet a-check mit Exit 2.
- **Beispiele:** Baum unter `tools/repo/architecture/beispiele/baum/`, je Beispiel eigene Dateien mit dem Präfix
  `B<nr>`; jedes Beispiel, das auf eine Klasse zeigt, bringt deren Datei mit, damit kein Beispiel von einer Klasse des
  Projekts abhängt. Erwartete Menge `erwartet.txt`, je Zeile `B<nr> pfad:zeile: regel`, verglichen als Multimenge. Die
  Kopie enthält allein, was a-check liest: `.a-check.yml`, `settings.gradle.kts`, die Sollform und die versionierten und
  neuen Dateien unter `blf/`, `iam/` und `referenzanwendung/`. Die Schlüsselprobe hängt `allow: []` an die
  `.a-check.yml` der Kopie und erwartet Exit 2 mit der Meldung des Aufrufskripts, ohne Ausgabe von a-check.
- **Werkzeuge (F-7):** `architecture-check.sh` ruft `docker`, `id`, `grep`, `mkdir`, `rm`, `cat`;
  `architecture-fixtures.sh` dazu `git`, `tar`, `mktemp`, `cp`, `sed`, `sort`, `diff`. Ins Inventar kommt, was dort
  fehlt; GNU-Optionen nutzen beide nicht.
- **Tests:** Die DoD bindet an
  [LH-QA-04](../../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
  [LH-QA-15](../../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene) und
  [LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung) über
  `SPEC-082`: der Lauf der Beispiele und die Mutationen (a) verbotene Projektkante in einer echten Build-Datei, (b)
  `java.sql.Connection` ohne Import im Kern, (c) eine Zeile aus `erwartet.txt` entfernt, (d) neues Modul in
  `settings.gradle.kts` ohne Sollform, dazu die vier Mutationen der Fitness Function der ADR.
- **Out-of-Scope bleibt §1**; dazu: Kein Beispiel prüft die Referenzanwendung, und keine Shape trägt sie.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [ADR-0069](../../adr/0069-a-check-allein-als-architektur-pruefer.md) steht auf
`main` mit Status `Accepted`. Grund: Der Slice lockert ein Gate, und AGENTS.md §3.6 verlangt dafür eine ADR; er löst
außerdem Stellen von [ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md) und
[ADR-0001](../../adr/0001-hexagonale-kotlin-module.md) ab, die `Accepted` sind. Beides deckt nur die angenommene ADR —
als `Proposed` schlösse der Slice wie `slice-004` mit einer Abweichung von einer Accepted-ADR, die allein eine
Proposed-ADR deckt (`BEO-ALL/abweichung-gedeckt-von-proposed-adr`). Die Annahme bestätigt zugleich die Lesart des
Lastenhefts nach Nr. 6; hält eine strengere Lesart sie auf, bleibt der Slice in `open/`. Und die Folgepflicht an die
Spezifikation gilt „vor der Umsetzung“; sie ist der erste Commit dieses Slice. `slice-004` liegt in `done/`. Der
Entwurf 0070 ist keine Vorbedingung (Nr. 5: ohne ihn läuft der Satz ungestempelt).

**Rückführungen:**

- `in-progress` → `next`: Spezifikation und Umstellung passen nicht in einen Lauf oder eine Review-Sitzung; dann wird
  der Commit an die Spezifikation ein eigener Slice davor.
- `in-progress` → `open`: a-check `v0.24.0` trägt eine Eigenschaft nicht, die die ADR annimmt (Allowlist je
  Build-Datei, `mode: exact` mit `expect:`, `constructs` mit `match: regex` und Zone als Liste, Abbruch bei kaputter
  Konfiguration), oder die Allowlists oder die Muster zeigen auf dem Baum einen Befund, den weder eine Änderung am
  Code dieses Slice noch eine sichtbare Änderung der Regel ohne Ausnahme nach Nr. 3 f) behebt; dann entscheidet der
  Architect.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig; `make gates` ist auf dem Closure-Stand grün und fährt `architecture-check` und
`architecture-fixtures`; die gemessene Wandzeit von `make architecture-check` liegt unter 3 s (Re-Evaluierungs-Trigger
der ADR) und steht in §7, ebenso die zwei Proben bei der Einführung; Review-Report und Closure-Notiz mit Lerneintrag
liegen vor. CO-001 ist auf Vorgabe des Operators schon im Slice aufgelöst (§3, Fortschreibung): Verifikation und
Geschichte (Inhalt), reiner `git mv` nach `done/` der Carveouts (AGENTS.md §3.3), danach Index und Verweise. Die
zweite Hälfte seines Auflösungs-Triggers, dieser Slice in `done/`, tritt mit dieser Closure ein; bis dahin nennt
CO-001 sie als offen.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die `shapes`-Regex je Modul oder ein Muster in `constructs` ist zu spröde: Eine harmlose andere Schreibweise in einer
  Build-Datei (Katalog statt Koordinate, Zeilenumbruch, Reihenfolge) wird `shape-unlisted`, ein Muster trifft eine
  Zeichenkette, oder ein zu weiter Ausdruck lässt eine verbotene Kante durch. Ohne Ausnahmeweg (Nr. 3 f)) blockiert
  ein Fehlbefund, bis Code oder Regel geändert sind. — **Ausgang:** weiter offen: →
  `BEO-ALL/waechter-verbietet-ueber-die-klasse-hinaus` (Begründung in §7).
- Verlorene Prüfschärfe fällt erst im Review auf: Ein Fall, den eine der 48 Fixtures hielt, steht weder unter den
  neunzehn Beispielen noch unter den akzeptierten Negativen der ADR (`BEO-ALL/umschnitt-verliert-entschiedenes`). Dann
  ist eine Folge-ADR fällig, keine stille Erweiterung des Slice; die Zuordnung in §7 soll es vor dem Review zeigen. —
  **Ausgang:** entfallen (Begründung in §7).
- Folgearbeit an [ADR-0067](../../adr/0067-port-module-und-domain-modelle.md) und
  [ADR-0068](../../adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md) bleibt liegen. Wird eine von
  ihnen ohne den Nachzug angenommen, den die ADR verlangt, weicht der Code nach diesem Slice von einer Accepted-ADR ab.
  Die Stellen, je ADR:
  - [ADR-0068](../../adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md): Nr. 2 „prüft der Modulgraph“
    wird „prüfen die Allowlists der Build-Dateien“; Nr. 3 und 4 (Regel-ID aus den Rollen, Menge der bekannten
    Regelnamen), die Ableitung `HEX-05` für Kern → Typmodul und der Ausgang des Trigger-Audits zu „Befund ohne
    Zuordnung“ entfallen; in §Konsequenzen „Modulgraph und Bytecode melden die Kante weiter“, „trägt allein der
    Modulgraph“ und der Befund ohne HEX-Rolle (Exit 2) gehen auf die Allowlists bzw. entfallen; Option J und Fitness
    Function: `ARCH-NEG-09`, `-14` bis `-16` als Beispiele 6 bis 9 mit dem Regelnamen, `ARCH-NEG-09-typmodul`,
    `TYPMODUL-ALS-ZIEL` und `A-CHECK-KONFIGURATION` entfallen; die Trigger auf `rollen.txt` und `kanten.txt` zeigen auf
    `.a-check.yml`. An ihr hängen zudem die Risiken 2, 9 und 12 aus `slice-004`.
  - [ADR-0067](../../adr/0067-port-module-und-domain-modelle.md): Nr. 7 b) bleibt Begriffsbestimmung, keine Prüfung des
    Gates; Option E der Erkennung („braucht den Bytecode“); Fitness Function „Hexagon-Regeln je Modul“ — Nr. 7 a) über
    `constructs`, Nr. 7 b) im Review, `ARCH-NEG-17` mit einem Fall (Beispiel 10); die zwei Zeilen „Gradle-Projektgraph“
    — Allowlists und Kanten der Schichten, `ARCH-NEG-21` und `-22` als Beispiele 15 und 16 mit dem Regelnamen statt
    `SPEC-076.g` und `HEX-04`; die Folgepflicht zu diesen Regel-IDs und die Fälle nach Nr. 7 b) entfallen; die Akzeptanz
    „die der Modulgraph meldet“ wird „die die Allowlist meldet“.

  — **Ausgang:** entfallen (Begründung in §7).
- Kopplung an `slice-005`: Dessen Plan trägt den Ausnahmevertrag nach `SPEC-080` und `ARCH-NEG-06` für
  `make solid-check` selbst und startet erst mit diesem Slice in `done/`; er setzt voraus, dass der erste Commit hier
  `SPEC-080`, `SPEC-082` und `SPEC-111` so nachzieht, dass `ARCH-NEG-06` und `SOLID-EXC-01` an `solid-check` stehen.
  Fehlt eine dieser Stellen, tritt der Start von `slice-005` nicht ein, und der Ausnahmevertrag hat keinen Träger
  (`BEO-ALL/uebergebener-befund-ohne-traeger`). Zwischen den beiden Slices gibt es kein Gate mit Ausnahmen, weil
  `solid-check` erst mit `slice-005` entsteht. — **Ausgang:** entfallen (Begründung in §7).
- a-check `v0.24.0` trägt eine Annahme der ADR nicht, wie in `slice-004` die Rolle des Kerns (Rückführung nach `open`,
  §4). — **Ausgang:** entfallen (Begründung in §7).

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

- **Was hat funktioniert:** `make architecture-check` prüft allein mit a-check, ohne Gradle, und die neunzehn Beispiele
  laufen samt Schlüsselprobe in einem a-check-Lauf wieder in `make gates`. Die Verifikation fand jede tragende Regel
  unter einer eigenen Mutation aus dem behaupteten Grund rot (M1 bis M5), die Sperre gegen `allow` und
  `markers.ignore_symbols` in acht Schreibweisen mit Exit 2 vor dem Start von a-check (M6) und den Bestand der
  Beispiele fest (M7, M7b). Entfernt sind Gradle-Task, Plugin, der Kotlin-Code in `build-logic`, der ArchUnit-Pin, fünf
  Regeldateien und 48 Fixtures; der Lauf der Beispiele braucht ≈ 1,2 s statt 614 bis 644 s.
- **Messung im Closure-Lauf** (§5; V-3): Rechner w3, Last 0,1 bis 0,3 (ruhig), Stand `238388c` (Code des Slice wie in
  der Verifikation). Gemessen ist das Target, also samt der Werkzeug-Prüfungen, die `repo.mk` jedem Gate voranstellt:
  `make architecture-check` 1,16 bis 1,19 s in drei Läufen, `make architecture-fixtures` 1,22 und 1,25 s. Die
  Verifikation maß auf w2 unter Last ≈ 2 für das Target 2,09 bis 2,15 s. Beide unter 3 s, dem Trigger der
  [ADR-0069](../../adr/0069-a-check-allein-als-architektur-pruefer.md).
- **Was ging anders als geplant:**
  - Der Gegenstand selbst ist ein Rückbau. `slice-004` hat die Spezifikation wörtlich gebaut — JSON und JUnit XML,
    Regel-IDs `HEX-nn`, eine Prüfung im Bytecode, Fixtures je Variante —, und keines davon verlangt ein Kriterium von
    [LH-QA-04](../../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
    [LH-QA-15](../../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
    [LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung) oder
    [LH-FA-20](../../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln)
    ([ADR-0069](../../adr/0069-a-check-allein-als-architektur-pruefer.md) §Kontext). Gekostet hat das vier Prüfrunden in
    `slice-004`, rund 1 000 Zeilen Kotlin, 48 Fixtures und ein `make gates` von elf Minuten (CO-001). Sichtbar wurde
    es erst mit der Frage des Operators am 2026-12-01, ob das Gate über das Ziel hinausgeschossen sei.
  - Zwei Mutationen aus den Fitness Functions angenommener ADRs lassen den Lauf grün (F-2, V-1); a-check vergibt
    `app-impurity` und `lateral-adapter` nach den Rollen, nicht nach `edges`. Geprobt hat das erst der Slice, nicht die
    Durchsicht vor der Annahme.
  - Die Sperre gegen `allow` erkannte den Schlüssel nur ungequotet (F-1, MEDIUM); korrigiert in `4ab4431` und
    `2d49d73`. Der Lauf der Beispiele hielt die Zahl der Beispiele nicht (F-3); seit `2d49d73` hält sie die Konstante
    im Skript.
  - CO-001 ging auf Vorgabe des Operators schon im Slice nach `done/`, vor der zweiten Hälfte seines Triggers (F-4).
    §5 beschreibt den Ablauf seit `25d5589`; die zwei Sätze in §3, die dem widersprachen, sind bei dieser Closure
    bereinigt (V-6).
- **Reviews:** `docs/reviews/2026-12-01-slice-047.md` (Stand `1571adf`; 0 HIGH, 1 MEDIUM, 4 LOW, 5 INFO). Nachblick
  desselben Reviewers auf die Korrekturen `4ab4431` bis `25d5589` ohne eigenes Dokument; Quelle ist seine Meldung im
  Gruppenkanal am 2026-12-01 um 18:55 („F-1 bis F-4 geschlossen, make gates grün, Schlüsselprobe in 6 Schreibweisen
  Exit 2“), im Repository bleibt davon keine Spur. Verifikation `docs/reviews/2026-12-01-slice-047-verifikation.md`
  (Stand `f916b34`; DoD bestätigt, 1 LOW, 7 INFO). Die DoD-Zeile „Review“ stützt sich auf Report und Nachblick; die
  Schließung von F-1 und F-3 belegen die Proben der Verifikation (M6, M7, M7b), nicht der Nachblick allein (V-8).
- **Abweichung im Beleg von DoD 3 (V-1, A-1):** Entschieden: abhaken mit benannter Abweichung, keine Folge-ADR.
  - DoD 3 verlangt, dass jede der vier Mutationen der Fitness Function von
    [ADR-0069](../../adr/0069-a-check-allein-als-architektur-pruefer.md) den Lauf rot macht. Drei sind rot; „eine Kante
    vom Kern zu einer Adapterschicht in `edges` erlaubt“ bleibt grün, ebenso „eine Kante zwischen den Adapterschichten
    in `edges`“ aus
    [ADR-0068](../../adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md). Ersatzmutation:
    `kern` → `iam-app` in `edges` erlaubt, der Lauf wird rot (B07 fehlt; Belege unten).
  - Gelockert ist nichts. a-check meldet Kanten vom Kern in eine Adapterschicht und zwischen Adapterschichten nach den
    Rollen, eine erweiterte `edges`-Zeile öffnet sie nicht; die Eigenschaft hält stärker, als beide ADRs annehmen.
    Falsch ist das Beispiel der Mutation, nicht die Entscheidung.
  - Vermerk für die nächste ADR, die
    [ADR-0069](../../adr/0069-a-check-allein-als-architektur-pruefer.md) oder
    [ADR-0068](../../adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md) berührt: Sie fasst die
    Mutation kantenabhängig (A-1). Ebenso A-3: Nr. 4 sagt, der Lauf rufe das Aufrufskript „einmal“ mit `allow`;
    gebaut sind sechs Aufrufe in sechs Schreibweisen, ohne zweiten a-check-Lauf (V-2). Träger beider Vermerke ist
    diese Notiz. A-2 ist erledigt: [ADR-0069](../../adr/0069-a-check-allein-als-architektur-pruefer.md) nennt
    [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) seit `a167b44` als Link (Referenz-Nachzug nach
    Modul 4, Entscheidung unverändert).
- **CO-001:** Mit dem Übergang dieses Slice nach `done/` tritt die zweite Hälfte seines Auflösungs-Triggers ein; die
  erste (`architecture-fixtures` in `GATE_CHECKS`, `make gates` unter einer Minute) belegt die Verifikation mit 54,5 s.
  Der Carveout ist damit vollständig aufgelöst; Geschichte und Index sind nachgezogen, die Datei liegt schon in
  `carveouts/done/`. Grenze (V-4): Unter einer Minute bleibt `make gates` mit übernommenen Stempeln; nach einer
  Änderung am Rahmen der Tests fahren alle Test-Einheiten (64 s im Implementer-Lauf). Die Zeit liegt in `make test`,
  nicht in den Beispielen (≈ 1,2 s), deren Laufzeit der Grund des Carveouts war.
- **Steering-Loop-Eintrag:** Geschärfte Regel, vorgeschlagen für den Lese-Schritt der Closure von
  `wave-001-geruest-und-gates`: Bevor ein Slice ein Gate baut, hält der Plan jede Festlegung der Spezifikation, die er
  bauen will, gegen das Kriterium des Lastenhefts, das sie präzisiert; was kein Kriterium verlangt, legt er dem Operator
  als Wahl vor, statt es wörtlich zu bauen. Anlass ist der Gegenstand dieses Slice (oben, erster Punkt unter „anders als
  geplant“). Dazu für die Durchsicht einer ADR: Nennt ihre Fitness Function Mutationen, werden sie vor der Annahme
  gegen das Werkzeug am Pin geprobt; eine grüne Mutation ist ein Befund der Durchsicht, nicht erst der Verifikation.
  Beide Beobachtungen stehen 1× im Register (unten). Kein Zielort und kein Herkunfts-Anker: Verkörpert ist mit diesem
  Slice nichts (`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln).
- **Beobachtungs-Register (`../observations/`):**
  - `BEO-ALL/spezifikation-ueber-das-lastenheft-gebaut/` neu angelegt, Beleg `evidence/slice-004.md` (der Vorgang,
    der baute; erkannt bei diesem Slice) — 1×.
  - `BEO-ALL/fitness-mutation-wirkungslos/` neu angelegt (F-2, V-1) — 1×.
  - `evidence/slice-047.md` in `BEO-ALL/waechter-zusage-gilt-am-rand-nicht` ergänzt (F-1: Sperre nur für die
    ungequotete Form) — 4×. Stand bleibt `offen` bis zum Lese-Schritt der Welle, wie seit `slice-004` vorgeschlagen.
  - `evidence/slice-047.md` in `BEO-ALL/bestandszahl-ohne-pruefung` ergänzt (F-3) — 2×, Stand `offen`. §3 erwartete
    den Wegfall, weil die erwartete Menge jedes Beispiel halte; sie hält die Befunde vorhandener Beispiele, nicht deren
    Zahl. Den Fall dieses Gates hält seit `2d49d73` die Konstante im Skript; gestrichen ist die Beobachtung damit nicht,
    die Klasse kann an jeder anderen Beschreibung wieder auftreten.
  - `BEO-ALL/werkzeugfehler-statt-befund` — Stand `gestrichen`: Der Überführungsschritt, der einem a-check-Befund eine
    HEX-Regel zuordnen musste und ohne Zuordnung Exit 2 gab, ist entfernt; der Exit von a-check ist der Exit des Gates,
    jeder Befund ist Exit 1 mit dem Regelnamen von a-check.
  - `evidence/slice-047.md` in `BEO-ALL/waechter-verbietet-ueber-die-klasse-hinaus` ergänzt (Risiko 1) — 2×.
  - `evidence/slice-047.md` in `BEO-ALL/korrektur-erzeugt-neue-luecke` ergänzt (V-5, V-6) — 12×, Stand bleibt
    `verkörpert`; wie bei `slice-004` und `slice-040` ein Auftreten außerhalb eines Spec-Reviews.
  - `evidence/slice-047.md` in `BEO-ALL/folgepflicht-einer-adr-ohne-traeger` ergänzt — 2×: Die Folgepflicht aus
    [ADR-0069](../../adr/0069-a-check-allein-als-architektur-pruefer.md) an den Security Owner, `THR-031` nach der
    Umsetzung neu zu bewerten, wird mit dieser Closure fällig und hat keinen Slice; auffangen würde sie erst die
    Freigabeschwelle zum Release (`wave-008-release`).
  - `evidence/slice-040.md` in `BEO-ALL/target-zeile-hinter-dem-inhalt` nachgetragen (V-6 der Verifikation von
    `slice-040`: die Zeile von `make durchstich` nannte die Neuberechnung erst nach der Verifikation) — 2×. Die Closure
    von `slice-040` hatte den Beleg nicht eingetragen; der Beleg in `evidence/slice-041.md` nennt das.
  - Geprüft und nicht zitiert: `BEO-ALL/umschnitt-verliert-entschiedenes` und
    `BEO-ALL/uebergebener-befund-ohne-traeger` — Risiken 2 und 4, beide entfallen.
    `BEO-ALL/abweichung-gedeckt-von-proposed-adr` — der Start wartete auf die Annahme der ADR, und
    [ADR-0067](../../adr/0067-port-module-und-domain-modelle.md) und
    [ADR-0068](../../adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md) sind angenommen.
    `BEO-ALL/messung-unter-fremdlast` — die Last des Implementer-Laufs steht in seinem Protokoll, die Closure-Messung
    lief ruhig, und der Trigger hält unter beiden. `BEO-ALL/zusage-ohne-prueffall` und `BEO-ALL/dod-sagt-ungebautes-zu`
    für F-9 und V-7 — dort sagen Lastenheft bzw. DoD zu, hier die Spezifikation, und
    [ADR-0069](../../adr/0069-a-check-allein-als-architektur-pruefer.md) Nr. 7 und §1 benennen die Lücke.
  - Über der Schwelle steht keine neue Beobachtung; `waechter-zusage-gilt-am-rand-nicht` stand schon dort, dazu die
    verkörperte `korrektur-erzeugt-neue-luecke`.
- **Folge-Slices:** keine neuen. Mit diesem Slice in `done/` ist der Start-Trigger von `slice-005` erfüllt (dessen §4);
  der Übergang ist nicht Teil dieser Closure. Die Stempel der Beispiele trägt `slice-046` nach
  [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md); nach Review F-8 geht an ihn allein die Umsetzung
  der Eingangsliste.
- **Übergeben, ohne eigenen Slice:** die Neubewertung von `THR-031` durch den Security Owner
  ([ADR-0069](../../adr/0069-a-check-allein-als-architektur-pruefer.md) Nr. 7; Register oben).
- **Befunde ohne Korrektur im Code, je Ausgang:**
  - V-2 (INFO) — **bewusst stehen gelassen:** Obermenge ohne zweiten a-check-Lauf; die ADR-Seite ist A-3 oben.
  - V-3 (INFO) — **erledigt** mit der Closure-Messung oben (Rechner, Last, Target).
  - V-4 (INFO) — **bewusst stehen gelassen** als Grenze, unter CO-001 oben.
  - V-5 und F-10 (INFO) — **bewusst stehen gelassen:** Die Spalte „genutzt von“ des Inventars ist unvollständig, die
    Prüfung der Anwesenheit wirkt (`make environment-check-repo` grün).
  - V-6 (INFO) — **erledigt** bei dieser Closure (§3).
  - V-7 und F-9 (INFO) — **weiter offen:** `SPEC-076` d) und `SPEC-253` Nr. 1 b) sagen zu, `architecture-check` weise
    Logik im Typmodul ab; das Gate prüft sie nicht. Trigger: der Teil Logik von `ARCH-NEG-12` in `wave-002-ports`
    (Roadmap-Zeile) oder ein Spec-Review dieser Stellen, je nachdem, was zuerst kommt. `SPEC-225`, den der erste
    Commit präzisierend änderte, ist in „Berührte Spec-Stellen“ nachgetragen.
  - V-8 (INFO) — **erledigt:** Belege oben unter „Reviews“.
  - F-5 (LOW) — **vermerkt:** `83e84a0` und `99ac32b` nennen Struktur-IDs in der Commit-Message (`AGENTS.md` §5
    Regel 1); die Commits liegen auf `main` und bleiben.
  - F-6, F-7 (INFO) — **bewusst stehen gelassen:** keine Abweichung von einer Entscheidung; Regelzeilen ohne eigenes
    Beispiel nimmt die ADR an (Beispiel je Fall, nicht je Variante). F-8 (INFO) unter „Folge-Slices“.
- **Risiken aus §6:**
  1. Allowlist zu spröde — **weiter offen:** → `BEO-ALL/waechter-verbietet-ueber-die-klasse-hinaus`. Eingetreten in
     der Form der geschlossenen Liste: Drei frühere Gegenproben (Micrometer-Starter, OTLP-Adapter, Snappy) wären heute
     `shape-unlisted`, und jede neue Bibliothek oder Kante braucht eine Zeile unter `shapes`. Ein zu weiter Ausdruck
     ist nicht aufgefallen (Review P4, Verifikation M2); Treffer in Zeichenketten sind ein akzeptiertes Negativ der
     ADR (a-check-Issue #23). Trigger: das erste Modul, dessen zulässige neue Abhängigkeit als `shape-unlisted`
     blockiert, oder a-check liefert #15 (Kanten aus Build-Dateien ersetzen die Regex je Modul).
  2. Verlorene Prüfschärfe — **entfallen:** Jede der 48 Fixtures hat in der Tabelle unten genau eine Zeile, die
     Verifikation hielt die Namen gegen den Stand `4717a74`, und das Review fand keinen Fall ohne Zeile. Was jetzt rot
     statt grün ist (drei Gegenproben), ist Risiko 1, keine verlorene Schärfe.
  3. Folgearbeit an [ADR-0067](../../adr/0067-port-module-und-domain-modelle.md) und
     [ADR-0068](../../adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md) — **entfallen:** Beide sind
     angenommen und tragen die Nachzüge auf die Allowlists vor ihrer Annahme (Verifikation, „Offen bis Closure“); der
     Code weicht von keiner Accepted-ADR ab (Verifikation zu `AGENTS.md` §3.5).
  4. Kopplung an `slice-005` — **entfallen:** `SPEC-080`, `SPEC-082` und `SPEC-111` stellen `ARCH-NEG-06` und
     `SOLID-EXC-01` an `solid-check` (Verifikation, DoD 1); mit dieser Closure tritt der Start von `slice-005` ein.
  5. a-check trägt eine Annahme nicht — **entfallen:** `v0.24.0` trägt jede Annahme, die DoD 2 nennt (Verifikation,
     „Offen bis Closure“; M6 zum strengen Parser). Die grüne Mutation aus V-1 ist kein fehlendes Können, sondern die
     strengere Regel.
- **Drei Paarungen:** prüft die Closure der Welle.

**Belege des Implementer-Laufs** zu DoD 2 und 3 (Basis `main` mit `slice-040`, `slice-041`, `slice-045`):

**Messung** (Wandzeit, Rechner mit Last ≈ 4 durch parallele Läufe, also nicht ruhig): `make architecture-check` 1,04 bis
1,22 s in fünf Läufen, davon das Aufrufskript allein 0,42 bis 0,44 s; `make architecture-fixtures` 1,16 bis 1,20 s in
drei Läufen; a-check über den Baum 0,38 s. `make gates` 64 s mit allen 22 Test-Einheiten (Stempel nach der Änderung an
`build-logic` ungültig), 18 s mit 20 übernommenen Stempeln.

**Proben bei der Einführung:** (1) Neues Modul `blf-neu` in `settings.gradle.kts`, Sollform unverändert:
`settings.gradle.kts:36: shape-differs`, Exit 1. (2) Zyklus zweier Projekte (`blf-model` → `blf-rules`, `blf-rules` →
`blf-model`): `make test` bricht nach 12 s mit „Circular dependency between the following tasks“ ab (Exit 2);
`architecture-check` meldet dieselbe Kante als `shape-unlisted` in der Build-Datei von `blf-model`.

**Mutationen:** Rot (Exit 1) wurden: verbotene Projektkante `blf-engine` → `blf-persistence-postgresql` in der echten
Build-Datei (`shape-unlisted`); `java.sql.Connection` ohne Import in `RuleStands.kt` (`construct-leak`); Zeile `B13` aus
`erwartet.txt` entfernt (überzählige Zeile); aus der Fitness Function der ADR `org.springframework` aus `tech` entfernt
(B01 fehlt), `blf-engine` in der Allowlist von `blf-api` (B11 fehlt), `java.io` aus der Sperrliste (B18 in
`open-iam-identity-types` fehlt). **Grün blieb** die Mutation „Kante vom Kern zu einer Adapterschicht in `edges`
erlaubt“ (`kern` → `driven`, auch dazu `kern` → `blf-engine-driving`): a-check meldet einen Import aus einer Schicht der
Rolle `app` in eine der Rolle `adapter` als `app-impurity` nach den Rollen, nicht nach `edges`; eine erlaubte Kante
öffnet ihn nicht. Die kantenabhängige Form (`kern` → `iam-app` erlaubt) macht den Lauf rot (B07 fehlt). Ebenso grün
bleibt die Mutation der Fitness Function von
[ADR-0068](../../adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md), eine Kante zwischen den
Adapterschichten in `edges` (`driving` → `driven` und `driven` → `driving` erlaubt): B08 und B09 melden weiter
`lateral-adapter`, den a-check nach den Rollen vergibt.

**Sperrliste und Schicht der Typmodule:** Beispiel 18 meldet in allen drei Typmodulen `construct-leak` (`java.io`,
`java.net`, Aufruf von `java.lang.ProcessBuilder`); kein Eintrag der Zone (`blf/`, `iam/ports/`, `iam/domain/`,
`iam/application/`, `iam/adapters/`, `iam/bom/`) ist Teilstring eines Pfads unter `iam/types/` mit den Paketen der
Beispiele. Die Rolle `app` der Schicht `iam-types`
([ADR-0068](../../adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md) Nr. 1) stört die Muster nicht:
`constructs` gilt unabhängig von der Schicht.

**Zuordnung der 48 Fixtures** — „Beispiel“: der Fall läuft im Lauf der Beispiele; „Muster“: dieselbe Zeile von
`.a-check.yml` trägt ihn, ohne eigenes Beispiel (Fall je Variante, entfällt nach
[ADR-0069](../../adr/0069-a-check-allein-als-architektur-pruefer.md) §Konsequenzen); „Negativ“: akzeptiertes Negativ der
ADR; „entfällt“: Gegenstand gibt es nach der ADR nicht mehr. Die Spalte „neu“ ist das Ergebnis, als jede Fixture einmal
gegen den neuen Prüfer lief (Kopie des Baums, ihr `baum/` darüber).

| Fixture | neu | Ausgang |
|---|---|---|
| `ARCH-NEG-01-spring`, `-micronaut`, `-kafka`, `-nats` | je `app-impurity` | Beispiel 1 bis 4 |
| `ARCH-NEG-02` | `shape-unlisted` | Beispiel 11 |
| `ARCH-NEG-06` | ohne Ausnahme rot | entfällt hier; Ausnahmevertrag an `solid-check` (`slice-005`) |
| `ARCH-NEG-08` | `shape-unlisted` (Koordinate) | Beispiel 13 (Import); die Koordinate ist Muster (Allowlist) |
| `ARCH-NEG-09` | `wrong-direction` | Beispiel 7 |
| `ARCH-NEG-09-typmodul` | `shape-unlisted`, `wrong-direction` | Muster (Allowlist, `edges`); Fall entfällt nach [ADR-0068](../../adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md) |
| `ARCH-NEG-10-anwendung` | `shape-unlisted` | Beispiel 12 |
| `ARCH-NEG-10-kern` | `shape-unlisted` | Muster (Allowlist) |
| `ARCH-NEG-14`, `-15`, `-16` | `app-impurity`, `lateral-adapter`, `lateral-adapter` | Beispiel 6, 8, 9 |
| `ARCH-NEG-17-kern` | `construct-leak` | Beispiel 10 |
| `ARCH-NEG-17-adapter`, `-domain` | je `construct-leak` | Muster (Port-Namen) |
| `ARCH-NEG-18` | `shape-unlisted` | Beispiel 14 |
| `ARCH-NEG-21`, `-22` | je `shape-unlisted` (Kante) | Beispiel 15, 16 (Import); die Kante ist Muster (Allowlist) |
| `BYTECODE-JDBC` | `construct-leak` | Beispiel 17 |
| `BYTECODE-ZWEITE-ROLLE` | `construct-leak` | Beispiel 19 |
| `TYPMODUL-JDK` | 2× `construct-leak` (`java.sql` zweifach gesperrt) | Beispiel 18 |
| `TYPMODUL-JAVA-LANG` | grün | Negativ: `Thread` und `ProcessBuilder` als bloßer Typ; die Aufruf-Form hält Beispiel 18 |
| `PAKET-OHNE-ZWEITE-ROLLE` | `construct-leak` | Muster (Paket der zweiten Rolle) |
| `TECHNIK-JNDI` | `app-impurity`, `construct-leak` | Muster (`tech`, JDK-Technik) |
| `TECHNIK-MYSQL`, `TECHNIK-DATADOG`, `MICROMETER-REGISTRY-STACKDRIVER` | je `shape-unlisted` | Muster (Allowlist) |
| `TYPMODUL-ALS-ZIEL` | `shape-unlisted` | Muster (Allowlist); Fall entfällt nach [ADR-0068](../../adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md) |
| `HEX-05-ADAPTER-SCHNITTSTELLE`, `-KERN` | `shape-unlisted` (Kante der Fixture), kein `HEX-05` | Negativ `HEX-05` |
| `HEX05-GRENZE-DOMAIN`, `-KOMPOSITION` | grün | Negativ `HEX-05` |
| `OHNE-ROLLE`, `VERZEICHNIS-AUSSERHALB` | grün | Negativ Prüfaufbau; ein neues Modul fängt die Sollform |
| `A-CHECK-KONFIGURATION` | Exit 2 (a-check) | entfällt: Verhalten von a-check bei kaputter Konfiguration (ADR Nr. 4) |
| `AUSNAHME-HEX02-KERN`, `GEGENPROBE-AUSNAHME`, `GEGENPROBE-AUSNAHME-HEX02-ANWENDUNG` | grün bzw. rot ohne Ausnahme | entfällt: keine Ausnahme (Nr. 3 f)) |
| `GEGENPROBE-DOMAIN-AUFRUF`, `-KOMPOSITION`, `-TYPMODUL`, `-TYPVERWEIS`, `-VERTRAG-FACHMODULE` | grün | entfällt (Gegenprobe); grün wie zuvor |
| `GEGENPROBE-MICROMETER-STARTER`, `-OTLP-ADAPTER`, `-SNAPPY` | je `shape-unlisted` | entfällt (Gegenprobe); jetzt rot, weil die Allowlist des Moduls die Koordinate nicht führt — Risiko 1 |

Gezählt: 48 Fixtures, jede in genau einer Zeile. Ein Fall, den keine Zeile hält, ist nicht aufgefallen; drei frühere
Gegenproben sind jetzt rot (letzte Zeile).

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
