# Slice slice-004: Architektur-Gate `make architecture-check`

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus
`open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD
bleiben leer.

**Welle:** wave-001-geruest-und-gates.

**Bezug:** [LH-FA-20](../../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln),
[LH-QA-04](../../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
[LH-QA-15](../../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
[LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung);
[ADR-0001](../../adr/0001-hexagonale-kotlin-module.md),
[ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md).

**Berührte Spec-Stellen:** `SPEC-022`, `SPEC-061`, `SPEC-075`, `SPEC-076`, `SPEC-080`, `SPEC-081`, `SPEC-082`,
`SPEC-279`.

**Verantwortlich:** Claude Code auf open-iam-w3 (Zweig `slice-004`)

**Autor:** Claude Code (Planner). **Datum:** 2026-11-28.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `make architecture-check` weist eine verbotene Abhängigkeit mit Regel, Modul und Datei ab, bevor die erste
Fachklasse entsteht.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Fixtures `ARCH-NEG-03`, `ARCH-NEG-04`, `ARCH-NEG-11`, `ARCH-NEG-12`, `ARCH-NEG-19` und `ARCH-NEG-20` — sie
  brauchen Port- und Typdeklarationen (bei `ARCH-NEG-20` `ProcessStepPort`), die erst `wave-002-ports` bringt.
- `ARCH-NEG-07` (Entscheidung im Connector) — es gibt noch keinen Connector; die Roadmap-Zeile von `wave-006-adapter`
  führt die Fixture.
- Die Prüfung, dass die Worker und der Abbruch ihre Arbeit allein über `BackgroundWorkPort` bzw. `ProcessStepPort`
  auslösen (`SPEC-279` Nr. 2 d)) — die Ports entstehen in `wave-002-ports`, deren Roadmap-Zeile die Prüfung führt.
- `make module-boundary-check` als Alias und der ABI-Vergleich — gehören zu den Publikations-Gates
  (`wave-008-release`).
- Suppression und Heuristiken — `slice-005` übernimmt sie.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Modulgraph und Importverbote: `ARCH-NEG-01`, `-02`, `-08`, `-09`, `-10`, `-18` und `-21` lassen `make
      architecture-check` mit Exit 1 fehlschlagen; das Target hängt an `GATE_CHECKS`
      ([LH-QA-04](../../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
      [LH-QA-15](../../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene)).
      Beleg: Verifikation, DoD-Tabelle Zeile 1; ihre Einschränkungen V-1 und V-2 behoben und im Nachtrag bestätigt,
      V-6 in der Sache nachgewiesen (§7); `repo.mk` hängt das Target an `GATE_CHECKS`.
- [x] Hexagon-Regeln `HEX-01` bis `HEX-05` je Rolle und Paket (`SPEC-279`): `ARCH-NEG-14` bis `-17` und `-22` sind
      rot; ein Modul ohne Rolle ist Exit 2
      ([LH-FA-20](../../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln)).
      Beleg: Verifikation, DoD-Tabelle Zeile 2 mit Rot-Belegen P1, P2a und Prüfer-Mutationen M-G1, M-G2.
- [x] Bericht als JSON und JUnit XML mit Regel-ID, Modul, Datei und verletzter Abhängigkeit; Ausnahmen nur nach
      `SPEC-080`, eine abgelaufene (`ARCH-NEG-06`) blockiert
      ([LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung)).
      Beleg: Verifikation, DoD-Tabelle Zeile 3 mit P5a bis P5d; die Einschränkung V-3 behoben und im Nachtrag
      bestätigt (MG-6).
- [x] `make gates` grün. Beleg: Closure-Lauf auf `c4ec8b5`: Exit 0, d-check 299 Dateien ohne Befund,
      `architecture-check` Exit 0, `architecture-fixtures` 48 von 48 wie erwartet.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review.
      Beleg: Report, Nachschau und Nachtrag vom 2026-12-01, andere Läufe als der Implementer; zu den Korrekturen ohne
      Review mit Proben siehe §7 (V-7, W-2).
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist. Beleg: Verifikation, DoD-Tabelle Zeile 6
      (`harness/README.md` §Sensors und Werkzeuge, `harness/sensors/architecture-check.md`,
      `docs/developer/bauen-und-testen.md`).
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
| Prüfregeln im Build | neu | `SPEC-076`, `SPEC-279`; Rollen je Modul an einer Stelle |
| `.a-check.yml` und Pin des a-check-Images per Digest | neu | a-check ist Teil von `architecture-check` ([ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md), [ADR-0063](../../adr/0063-gepinnte-werkzeuge-und-testumgebungen.md) Nr. 5) |
| Überführung der a-check-Befunde in den Bericht | neu | `ruleId` `HEX-01` bis `HEX-06` (`SPEC-279`), JSON und JUnit XML (`SPEC-081`) |
| Testprojekte je Negativ-Fixture | neu | je Fixture genau eine verbotene Kante (`SPEC-082`) |
| `repo.mk`, `harness/README.md` | update | Target, `GATE_CHECKS`, Zeile in §Sensors |
| Abgleich der Verzeichnisse mit `build.gradle.kts` gegen `settings.gradle.kts` und die Matrizen | neu | Ein Verzeichnis außerhalb der Modulliste wird nicht gebaut, ein roter Test darin bleibt grün ([Review slice-003](../../../reviews/2026-12-01-slice-003-build-geruest.md), F-8; `SPEC-107`, `SPEC-110`) |

Ansatz: zuerst Modulgraph, dann a-check und die Bytecode-Regeln, dann Berichtsform. Eine leere Prüfmenge ist ein
Fehler, kein Grün. Vor der Einführung von a-check werden die Annahmen aus
[ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md) (Ausgabe,
Exit-Codes, Regelnamen, Image, Netzbedarf) am gepinnten Stand geprüft; weicht er ab, greift der Re-Evaluierungs-Trigger
der ADR.

Plan des Laufs (Schritt 4). Tests: die Fixtures der DoD; ihr Orakel ist `SPEC-082` (Exit 1, Regel-ID, Modul, Datei,
verletzte Abhängigkeit), die Exit-Codes folgen `SPEC-121` Nr. 4.

- **Annahmen aus [ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md) am Pin `v0.24.0`**
  (`sha256:188ae45c…`): Befundzeile `pfad:zeile: regel: meldung` auf stdout, Zusammenfassung auf stderr; Exit 0, 1,
  2 (ungültige Konfiguration ist 2); Regelnamen `core-impurity`, `app-impurity`, `port-impurity`, `lateral-adapter`,
  `tech-leak`, `wrong-direction` vorhanden; Lauf mit `--network none`; keine eigene JSON- oder JUnit-Ausgabe, die
  Überführung bleibt nötig. Abweichend von der Beschreibung der ADR trägt der Kern nicht die a-check-Rolle `domain`:
  `blf-model` und die Kern-Module importieren die Ports aus `blf-api`, und `domain` verbietet das. Der Kern ist `app`,
  die Port-Module sind `port`; der Import eines IAM-Moduls im Kern erscheint als `wrong-direction` statt
  `core-impurity`. Ob das den Re-Evaluierungs-Trigger der ADR berührt, entscheidet der Architect (§6).
- **Rollen an einer Stelle:** `tools/repo/architecture/rollen.txt` führt je Gradle-Projekt die Hauptrolle aus
  `SPEC-279` Nr. 2 und die Module mit zweiter Rolle. Der Prüfaufbau gleicht sie gegen `settings.gradle.kts`, gegen das
  Verzeichnis der Rolle und gegen die beiden Tabellen in `SPEC-279` Nr. 2 ab; jede Abweichung, ein Modul ohne Rolle und
  ein Verzeichnis mit `build.gradle.kts` außerhalb der Modulliste ist Exit 2.
- **Modulgraph** (Gradle, deklarierte Kanten aller produktiven Konfigurationen): Zyklen (`HEX-01`), erlaubte
  Projektkanten je Modul aus den Matrizen `SPEC-107`/`SPEC-110` (`tools/repo/architecture/kanten.txt`), verbotene
  Fremdkoordinaten je Rolle (`tools/repo/architecture/technik.txt`). Die Regel-ID folgt aus den Rollen beider Enden
  (`HEX-01` bis `HEX-05`); Kanten ohne HEX-Regel tragen die Adresse ihrer Festlegung als Regel-ID (`SPEC-061` für die
  Matrix, `SPEC-076.d` bis `.g`).
- **a-check:** `.a-check.yml` mit Schichten je Rolle und je Paket `adapter.driving`/`adapter.driven`, Pin in
  `a-check.mk` (Form von `d-check.mk`), Gate `a-check-verify` prüft, dass das gepinnte Image vorliegt. Die Überführung
  bildet Regelname und Rollen auf die Regel-ID ab; ein Befund ohne Zuordnung ist Exit 2.
- **Bytecode** (ArchUnit als Leser, gepinnt in `gradle/libs.versions.toml`): dieselben Kantenregeln auf Klassenebene
  samt Paket der zweiten Rolle, Technik-Pakete, `HEX-05` (Schnittstelle außerhalb der Port-Module, die ein anderes
  Modul implementiert oder aufruft), `SPEC-279` Nr. 2 c). Er läuft nur, wenn Modulgraph und a-check ohne Befund sind,
  weil die Fixtures sonst nicht übersetzen.
- **Ausnahmen** in `tools/repo/architecture/ausnahmen.txt` nach `SPEC-080`; abgelaufen ist Exit 1 mit `exceptionId` im
  Bericht, unvollständig, scope-fremd oder für `HEX-02` im Kern ist Exit 2.
- **Bericht:** `build/reports/architecture-check/` mit JSON und JUnit XML; die Prüfmenge (Module, Kanten, Dateien,
  Klassen) steht darin, ein leerer Modulsatz ist Exit 2.
- **Ablauf:** `tools/repo/architecture-check.sh` fährt a-check, dann Gradle (`gradle.sh architecture`) und liest den
  Status des Berichts. `tools/repo/architecture-fixtures.sh` kopiert den Baum je Fixture, legt die Overlay-Dateien aus
  `tools/repo/architecture/fixtures/<id>/` darüber und prüft Exit-Code und erwartete Zeilen; dazu eine Gegenprobe mit
  gültiger Ausnahme (Exit 0).
- **Targets** in `repo.mk` als angehängter Block: `architecture-check` und `a-check-verify` in `GATE_CHECKS`,
  `architecture-fixtures` als Gate; Zeilen in `harness/README.md` §Sensors. `make a-check-fetch` (kein Gate) holt das
  Image, `.viper.sh` ruft es; `harness/sensors/architecture-check.md` und die Entwicklerdoku beschreiben das Gate.
- **Nachtrag aus dem Review von `slice-039` (F-7):** `SPEC-279` Nr. 2 e) überlässt die Kante von `open-iam-domain`
  dem Modulgraph, `SPEC-076` führt dafür keine Regel. `SPEC-076` bekommt g) (`open-iam-domain` allein an `blf-model`
  und `blf-api`) und den Satz zu den Regel-IDs `SPEC-076.d` bis `SPEC-076.g`, `SPEC-082` das Fixture `ARCH-NEG-21`
  (`open-iam-domain` → `blf-engine`); eigener Commit an `spec/`. Der Modulgraph meldet die Kante als
  `SPEC-076.g`.
- **Folgepflicht aus [ADR-0067](../../adr/0067-port-module-und-domain-modelle.md):** neben F-7 das Fixture `ARCH-NEG-22`
  für `HEX-04` (ein Connector an `open-iam-provisioning`), im selben Commit an `spec/` samt Zeile `HEX-04` in
  `SPEC-279` Nr. 4. Mit dem Zuschnitt aus `slice-039` gehört die Referenzanwendung als Komposition in Rollen,
  Verzeichnisse und `composition_root` von `.a-check.yml`; die Port-Schichten in `.a-check.yml` nennen das Modul,
  sonst weist `port-locality` jeden Import eines Kern-Ports aus den IAM-Modulen ab (a-check-Regel, die die Überführung
  nicht zuordnet: Exit 2).
- **Nachtrag aus dem Review von `slice-004`:**
  - F-1: Die Überführung bildet a-check-Befunde allein auf `HEX-01` bis `HEX-05` ab, nach den Rollen beider Enden;
    ohne HEX-Regel ist der Befund ein Werkzeugfehler (Exit 2, wie
    [ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md) es festlegt). Die Kanten in `.a-check.yml`
    folgen darum den HEX-Regeln, nicht der Matrix: eine Schicht für die vier Fachmodule, Kanten nach innen erlaubt;
    die Rollen der Schichten bleiben. `SPEC-061` und `SPEC-076.*` vergibt allein der Modulgraph; der Bytecode vergibt
    ebenfalls nur HEX-IDs. `ARCH-NEG-18` führt darum die Projektkante mit ein und wird über den Modulgraph rot.
  - F-2: Kommentar zu den Port-Schichten in `.a-check.yml` im Indikativ.
  - F-4: `technik.txt` folgt den Klassen aus `SPEC-061`, `SPEC-076` a) und c) und `HEX-02` (Frameworks,
    Datenbanktreiber und Persistenz, Messaging, Workflow-Engines, Telemetrie-Clients und Exporter der Anbieter,
    Client-Bibliotheken der Ziele samt JNDI); neuer Besitzer `keiner` für die Exporter der Anbieter. Gegenproben:
    MySQL-Treiber im Kern, JNDI im Kern, Datadog in einem Fachmodul.
  - F-6: Die Regel für Schnittstellen eines Adaptermoduls nimmt die Komposition aus (`SPEC-279` Nr. 5); Fixtures für
    beide Fälle.
  - F-5: die Grenze der Port-Erkennung in `harness/sensors/architecture-check.md`.
- **Folgepflichten aus [ADR-0067](../../adr/0067-port-module-und-domain-modelle.md) Nr. 7 und
  [ADR-0068](../../adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md):**
  - `SPEC-279` Nr. 5 bezieht den Satz zu `HEX-05` auf Schnittstellen eines Adaptermoduls und nimmt für Kern und
    Anwendungsschicht die Erkennung am Namen oder an der Nutzung an der Grenze auf; eigener Commit an `spec/`.
  - Bytecode: ein Zweig vor der Ausnahme der Komposition. Eine Schnittstelle in Kern oder Anwendungsschicht außer
    den Port-Modulen ist ein Port (`HEX-05`), wenn eine Klasse außerhalb des Hexagons (Adaptermodul, Paket der
    zweiten Rolle, Werkzeug, Komposition) sie implementiert oder eine ihrer Methoden aufruft; im Domain-Modell zählt
    allein die Implementierung, ein Verweis auf den Typ nie.
  - Fixtures: `ARCH-NEG-17` im Domain-Modell; Nutzung an der Grenze durch die Komposition (Aufruf einer
    Schnittstelle in `open-iam-identity`) und durch einen Adapter (`blf-persistence-postgresql` implementiert eine
    Schnittstelle in `blf-model`); Gegenproben mit Exit 0: Vertrag zwischen Fachmodulen (`open-iam-governance`
    nutzt eine Schnittstelle in `open-iam-access`), bloßer Typverweis der Komposition, Aufruf einer Schnittstelle
    des Domain-Modells durch einen Adapter.
  - Grenze Nr. 4 in `harness/sensors/architecture-check.md`. `.a-check.yml` bleibt, wie sie ist.
- **Nachschau von `slice-004`:**
  - N2: Ein Typmodul hängt im Bytecode allein an Annotationen aus `blf-api`, der Kotlin-Standardbibliothek und den
    JDK-Datentypen nach `SPEC-254`; jede andere Klassenkante ist ein Befund `SPEC-076.d` (`SPEC-076` d)), auch ein
    JDK-Paket wie `java.sql`. Fixture `TYPMODUL-JDK` (Exit 1) und Gegenprobe `GEGENPROBE-TYPMODUL` (Exit 0).
  - N3: Micrometer gehört den Integrationen, die Registries der Anbieter bleiben verboten; `org.xerial` nur als
    `org.xerial:sqlite-jdbc` (eine Koordinate mit `:` trifft Gruppe und Artefakt). Gegenproben mit Exit 0.
  - N4: rote Fixture zur Schnittstelle eines Adaptermoduls, die der Kern nutzt (`HEX-05-ADAPTER-SCHNITTSTELLE-KERN`).
  - N1: geführt in §6 (akzeptiert in
    [ADR-0068](../../adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md)).
- **Verifikation von `slice-004`:**
  - V-1: `ARCH-NEG-08` führt den Exporter eines Anbieters in einem Fachmodul ein (`SPEC-082`), nicht den
    OTLP-Exporter; Gegenprobe: OTLP-Exporter und OTLP-Registry im Observability-Adapter mit Exit 0.
  - V-8: Ein Typmodul kennt aus `java.lang` nur die Typen aus `SPEC-254` und was Kotlin-Bytecode zwingend
    referenziert (eine geschlossene Liste im Prüfer); Fixture mit `java.lang.Thread` (Exit 1).
  - V-3: Eine Ausnahme für `HEX-02` ist allein im Kern ungültig (Exit 2, `SPEC-076` b)); in der Anwendungsschicht
    deckt sie ihren Befund wie jede Ausnahme nach `SPEC-080`. Fixtures für beide Fälle.
  - V-4, V-5: Micrometer als Präfix-Regel: produktneutrale Teile (`core`, `observation`, `commons`,
    `context-propagation`, `tracing`) gehören den Integrationen und dem Observability-Adapter, die OTLP-Registry dem
    Observability-Adapter, jede andere Registry gilt als Exporter eines Anbieters. Fixture mit der Registry für
    Stackdriver in der Spring-Integration (Exit 1).
  - V-2: entschieden in [ADR-0068](../../adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md) Nr. 2
    und 3. `.a-check.yml` erlaubt Kanten in die Schicht der Typmodule aus jeder Schicht außer `kern-port`,
    `kern-domain` und `kern`; Modulgraph, Überführung und Bytecode vergeben für Kern → Typmodul `HEX-05`, andere
    Kanten in ein Typmodul meldet der Modulgraph. `SPEC-279` Nr. 5 nennt die Kante aus dem Kern (eigener Commit an
    `spec/`). Fixtures `ARCH-NEG-09-typmodul` (zweimal `HEX-05`) und `TYPMODUL-ALS-ZIEL` (`HEX-04`).
- **Grenzen dieses Laufs:** Driving und Driven Ports unterscheidet die Prüfung nicht (`HEX-03` prüft die Kante zum
  Driven Adapter und seiner Technik, nicht den Aufruf eines Driven Ports); `HEX-06` und `SPEC-279` Nr. 2 d) bleiben
  draußen (§1).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-003` liegt in `done/`.

**Rückführungen:**

- `in-progress` → `next`: Modulgraph und Hexagon-Regeln passen nicht in einen Lauf.
- `in-progress` → `open`: Eine Regel aus `SPEC-279` ist so nicht maschinell prüfbar; dann ist
  [ADR-0001](../../adr/0001-hexagonale-kotlin-module.md) zu prüfen.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, jedes genannte Fixture nachweislich aus dem richtigen Grund rot, Review-Report und Closure-Notiz
liegen vor.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Auf leeren Modulen läuft die Importprüfung ins Leere und meldet Grün. — **Ausgang:** weiter offen: →
  `BEO-ALL/waechter-vor-dem-bestand` (Begründung in §7).
- a-check trägt am gepinnten Stand eine angenommene Eigenschaft nicht. — **Ausgang:** weiter offen: →
  `BEO-ALL/abweichung-gedeckt-von-proposed-adr`; Trigger: Annahme von
  [ADR-0068](../../adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md) durch den Operator (Begründung
  in §7).
- Die zweite Rolle je Paket (`SPEC-279` Nr. 2) lässt sich mit dem gewählten Werkzeug nicht prüfen. — **Ausgang:**
  entfallen (Begründung in §7).
- Die Rollentabelle im Prüfaufbau und in der Spezifikation laufen auseinander. — **Ausgang:** entfallen (Begründung in
  §7).
- Modulzuschnitt aus `slice-039` noch nicht reviewt; ein HIGH im Review zieht Regeln von `slice-004` nach.
  — **Ausgang:** entfallen (Begründung in §7).
- Die Quellen hängen an `open-iam-identity`, die Connectoren an `open-iam-provisioning`; nach `SPEC-110` und
  `SPEC-150` Nr. 1 ist das verboten, und die Modulgraph-Regel wird auf diesem Stand rot. — **Ausgang:** entfallen
  (Begründung in §7).
- `HEX-05` („Ports nur in `blf-api`/`open-iam-api`“) trifft die Schnittstellen `AssignmentGate` und `AccessGate`, die
  die Spezifikation in `open-iam-access` deklariert und `open-iam-governance` aufruft. — **Ausgang:** entfallen
  (Begründung in §7).
- „IAM-Domänenmodul“ in `ARCH-NEG-10` ist mehrdeutig (Fachmodule oder `open-iam-domain`). — **Ausgang:** entfallen
  (Begründung in §7).
- Offen beim Architect: F-3 (a-check-Rolle `app` statt `domain` für den Kern, Regel-ID ohne a-check-Regelname,
  Re-Evaluierungs-Trigger von [ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md)) aus dem Review
  von `slice-004`; entschieden in
  [ADR-0068](../../adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md) (Rollen der Schichten, Regel-ID
  aus den Rollen beider Enden), Proposed, umgesetzt in diesem Slice. — **Ausgang:** weiter offen: →
  `BEO-ALL/abweichung-gedeckt-von-proposed-adr`; Trigger: Annahme von
  [ADR-0068](../../adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md) durch den Operator (Begründung
  in §7).
- Offen beim Architect: F-5 (Erkennung der Ports am Namen) und F-11 aus dem Review von `slice-004`; entschieden in
  [ADR-0067](../../adr/0067-port-module-und-domain-modelle.md) Nr. 7 (Port am Namen oder an der Nutzung an der Grenze;
  ein Port im Domain-Modell ist ein Fall von `HEX-05`), Proposed, umgesetzt in diesem Slice. — **Ausgang:** entfallen
  (Begründung in §7).
- Ein a-check-Befund aus einem Typmodul oder dem Testkit hat keine HEX-Regel und endet als Werkzeugfehler (Exit 2
  statt 1, akzeptiert in [ADR-0068](../../adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md)). —
  **Ausgang:** weiter offen: → `BEO-ALL/werkzeugfehler-statt-befund`; Trigger aus der ADR: eine Negativfixture endet
  mit Exit 2 statt 1, erwartet mit `ARCH-NEG-12`; ein Modul erreicht ein Typmodul über eine erlaubte Kante (eine Zeile
  in `kanten.txt`); ein Modul mit der Rolle Deklaration entsteht, das kein IAM-Modul ist (eine Zeile in `rollen.txt`).
  Dazu gehört Technik ohne Besitzer im Testkit (etwa H2): a-check meldet sie als `tech-leak` ohne HEX-Regel, und für
  einen Werkzeugfehler gibt es keinen Ausnahmeweg nach `SPEC-080` (Nachschau N1).
- Verifikation V-2: Ein Import eines IAM-Typmoduls im Kern endete mit Exit 2 („Befund ohne Zuordnung“, a-check
  `wrong-direction: kern -> iam-types`), nicht mit Exit 1 nach `ARCH-NEG-09`; ebenso Connector → Typmodul.
  Entschieden in [ADR-0068](../../adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md) Nr. 2 und 3
  (Proposed) und umgesetzt in diesem Slice (`ARCH-NEG-09-typmodul`, `TYPMODUL-ALS-ZIEL`). — **Ausgang:** weiter
  offen: → `BEO-ALL/abweichung-gedeckt-von-proposed-adr`; Trigger: Annahme von
  [ADR-0068](../../adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md) durch den Operator (Begründung
  in §7).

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

- **Was hat funktioniert:** `make architecture-check` weist jede geprobte verbotene Kante mit Regel-ID, Modul, Datei
  und verletzter Abhängigkeit ab, aus drei Prüfern (Modulgraph, a-check mit Überführung, Bytecode) in einem Bericht als
  JSON und JUnit XML; leere Prüfmenge, fehlender Bericht und ein a-check-Befund ohne Zuordnung sind Exit 2, nie Grün.
  `make architecture-fixtures` fährt 48 Fixtures (34 mit Exit 1, 10 Gegenproben mit Exit 0, 4 Fehler des Prüfaufbaus).
  Jede Regel der DoD wurde in Verifikation und Nachtrag aus dem behaupteten Grund rot, auch unter Mutationen am Prüfer
  selbst (M-G1, M-G2, MG-3 bis MG-6). Die Rollen je Modul stehen an einer Stelle, und jeder Lauf hält sie gegen
  `SPEC-279` Nr. 2.
- **Was ging anders als geplant:**
  - Die Annahme aus [ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md) zur Rolle des Kerns trug
    am Pin nicht (Kern `app` statt `domain`). Gelöst ist das über eine Folge-Entscheidung,
    [ADR-0068](../../adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md), die mit ihrer Annahme zwei
    Teilentscheidungen von [ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md) ablöst (F-3), dazu
    Nr. 7 in
    [ADR-0067](../../adr/0067-port-module-und-domain-modelle.md) für die Erkennung eines Ports (F-5, F-11). Beide sind
    Proposed.
  - Vier Prüfrunden mit Korrektur statt einer: Review (2 HIGH, 4 MEDIUM), Nachschau (3 MEDIUM), Verifikation
    (2 MEDIUM, 5 LOW), Nachtrag der Verifikation (1 LOW). Fast jede Korrektur öffnete einen neuen Rand: die zu F-1 N1
    und N2, die zu N2 V-8, die zu N3 L-a und L-b (V-4, V-5), die zu V-4 und V-5 W-1; V-2 ist das Zielende von N1, das
    dessen Ausgang nicht deckte.
  - Die DoD nennt 13 Fixtures nach `SPEC-082`, es wurden 48. Die Ränder dazwischen fanden Review und Verifikation
    mit Mutationen, nicht der Plan: Erlaubtes ging durch bei F-4 (Technik nur nach Liste), F-5 (Port nur am Namen), N2
    (JDK-Typ im Typmodul), V-4 (Registry eines Anbieters nicht in der Liste) und V-8 (`java.lang` als Ganzes);
    Verbotenes über die Klasse der Spezifikation hinaus bei N3, V-5 und W-1.
  - Plan §3 und Prüfer sagen an zwei Stellen Verschiedenes: W-1 (`tracing` gilt im Plan als produktneutral, der
    Prüfer verbietet `micrometer-tracing` auch in den Integrationen) und V-9 (Plan: `SPEC-279` Nr. 2 c) im Bytecode,
    Prüfer: im Quelltext). Die Sensor-Beschreibung sagt V-9 richtig und nennt für W-1 die Klasse (Grenze Nr. 3).
  - Aufwand: Der Plan nennt keine Schätzung. Vom Anspruch bis zum letzten Korrektur-Commit lief der Slice an einem Tag,
    mit fünf Prüfläufen anderer Kontexte (Review, Nachschau, Nachtrag mit drei kurzen Blicken, Verifikation mit
    Nachtrag) und zwei Architect-Läufen.
- **Reviews:** `docs/reviews/2026-12-01-slice-004.md` (Stand `8a3e58c`), Nachschau
  `docs/reviews/2026-12-01-slice-004-nachschau.md` (Stand `870aa30`), Nachtrag
  `docs/reviews/2026-12-01-slice-004-nachtrag.md` (drei kurze Blicke ohne Proben, bis `7dcfd80`), Verifikation mit
  Nachtrag `docs/reviews/2026-12-01-slice-004-verifikation.md` (Stand `ef773df`, Nachtrag `7dcfd80`).
- **Korrekturen ohne Review mit Proben (V-7, W-2):** Entschieden: keine weitere Nachschau für `743b503` bis `ef773df`
  und `6a73595` bis `7dcfd80`.
  - Jede dieser Korrekturen hat ein anderer Kontext als der Implementer mit Proben geprüft: `743b503` bis `ef773df` die
    Verifikation (Rot-Belege P1 bis P7, M-G1, M-G2), `6a73595` bis `7dcfd80` ihr Nachtrag (19 Proben, MG-3 bis MG-6),
    je aus dem behaupteten Grund. Gelesen hat beide Commit-Folgen zusätzlich der Reviewer in den drei kurzen Blicken.
  - Seit der Nachschau ist kein HIGH offen, die Korrekturen beheben MEDIUM und LOW, und der Ertrag je Runde fiel bis
    auf W-1 (LOW, ein Fehlbefund mit Regel-ID und Ausweg über eine Ausnahme). Eine weitere Runde fände nach dem Muster
    der Runden davor einen weiteren Rand; welche Ränder zählen, entscheidet der Code, der mit `wave-002-ports` kommt
    (Risiko 1 unten), nicht eine fünfte Runde auf Fixtures.
  - Ohne Probe ist allein, was der dritte Blick als „laut Diff“ führt: Sensor-Beschreibung und Plan zu `7dcfd80`. Bei
    dieser Closure gelesen, kein Review: Grenze Nr. 5 der Sensor-Beschreibung nennt Quell- und Zielende, wie die
    Folgepflicht aus [ADR-0068](../../adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md) es
    verlangt.
  - Die DoD-Zeile „Review“ stützt sich auf Report, Nachschau und Nachtrag; die Prüfung der Korrekturen mit Proben ist
    Verifikation, nicht Review. Dieselbe Lesart wie bei `slice-039` und `slice-036` (dort V-4).
- **Vorbehalt der Verifikation (Architect-Läufe auf derselben Maschine):** Er genügt für das, was die Verifikation
  prüft. Die Rollen trennt der Kontext, nicht die Maschine, und beide Berichte prüfen den Code gegen die ADRs, nicht
  die ADRs. Ungeprüft bleibt damit der Inhalt von
  [ADR-0068](../../adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md) und von Nr. 7 in
  [ADR-0067](../../adr/0067-port-module-und-domain-modelle.md): Anders als
  [ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md) in `slice-038` hat sie kein anderer Kontext
  durchgesehen. Das gehört zur Annahme (offene Punkte unten).
- **Steering-Loop-Eintrag:** Geschärfte Regel, vorgeschlagen für den Lese-Schritt der Closure von
  `wave-001-geruest-und-gates`: Erkennt ein Wächter eine Klasse der Spezifikation an einer aufgezählten Form (Liste,
  Präfix, Name, Paket), nennt der Plan die Form vor dem Code und bringt je Form zwei Randfixtures mit — ein Mitglied
  der Klasse, das die Form nicht trifft (rot), und ein Nicht-Mitglied, das sie trifft (grün) —, oder die
  Sensor-Beschreibung nennt den Rand als Grenze. In diesem Slice fand kein Plan einen der acht Ränder oben, jeden fand
  eine Mutation von Review oder Verifikation. `BEO-ALL/waechter-zusage-gilt-am-rand-nicht` erreicht damit 3×; Zielort
  und Ausgang weist der Lese-Schritt zu. Kein Zielort und kein Herkunfts-Anker hier: Verkörpert ist mit diesem Slice
  nichts (`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln).
- **Beobachtungs-Register (`../observations/`):**
  - `evidence/slice-004.md` in `BEO-ALL/waechter-zusage-gilt-am-rand-nicht` ergänzt (F-4, F-5, N2, V-4, V-8) — 3×,
    Schwelle erreicht. Der Stand bleibt `offen` bis zum Lese-Schritt der Welle (Vorschlag im Steering-Loop-Eintrag);
    das Review hat mit F-4 und F-5 zugleich Reviewer-Skill §Pflege ausgelöst.
  - `evidence/slice-004.md` in `BEO-ALL/korrektur-erzeugt-neue-luecke` ergänzt — 9×, Stand bleibt `verkörpert`. Für
    den Lese-Schritt der Welle benannt: Die verkörperte Regel steht im Abschnitt Spec-Review des Reviewer-Skills; mit
    `slice-036`, `slice-039` und diesem Slice tritt die Beobachtung zum dritten Mal in Folge außerhalb eines
    Spec-Reviews auf.
  - `BEO-ALL/waechter-verbietet-ueber-die-klasse-hinaus/` neu angelegt (N3, V-5, W-1; Finding-Klasse der Nachschau) —
    1×.
  - `BEO-ALL/waechter-vor-dem-bestand/` neu angelegt für Risiko 1 — 1×.
  - `BEO-ALL/werkzeugfehler-statt-befund/` neu angelegt für Risiko 11 (N1, V-2 vor der Korrektur) — 1×.
  - `BEO-ALL/abweichung-gedeckt-von-proposed-adr/` neu angelegt für die Risiken 2, 9 und 12 (F-3, V-2) — 1×.
  - `BEO-ALL/bestandszahl-ohne-pruefung/` neu angelegt (eigene Beobachtung: die Sensor-Beschreibung nennt 48
    Fixtures, kein Lauf hält die Zahl gegen die Verzeichnisse) — 1×.
  - Geprüft und nicht zitiert: `BEO-ALL/folgepflicht-einer-adr-ohne-traeger` — die Folgepflicht „mit der Annahme“ aus
    [ADR-0068](../../adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md) hat noch keinen Träger, die
    ADR ist aber nicht angenommen; sie steht unter den offenen Punkten. `BEO-ALL/regel-verweist-auf-fehlende-zuordnung`
    — F-8 lässt nichts ungeprüft, die Fixtures laufen; es fehlt die Zeile in der Nachweis-Tabelle.
    `BEO-ALL/review-zitiert-stand-vor-dem-rebase` — jeder zitierte Commit liegt auf `main`.
    `BEO-ALL/zwei-gegenstaende-in-einer-arbeitskopie` — der fremde Gate-Lauf während der Verifikation lief in einem
    anderen Arbeitsbaum. `BEO-ALL/urheberregeln-oeffnen-ketten` (Sichtung in §8) — nicht berührt.
  - Über der Schwelle steht neu `waechter-zusage-gilt-am-rand-nicht`, dazu die schon verkörperte
    `korrektur-erzeugt-neue-luecke`.
- **Folge-Slices:** keine mit Kennung. Die Punkte unten übergibt dieser Slice der Closure von
  `wave-001-geruest-und-gates`, mit dem Vorschlag, sie in einem Folge-Slice „Rest des Architektur-Gates“ zu bündeln;
  die Kennung vergibt der Operator. Die Punkte 2 bis 5 ändern die Spezifikation, je ein eigener Commit an `spec/`.
  1. F-7 (LOW): `architecture-fixtures.sh` braucht GNU `find -printf`, `grep -z`, `cp --parents`, `wait -n` (bash ab
     4.3) und `diff`; kein Inventar prüft diese Fähigkeiten, `diff` steht in keinem (AGENTS.md §3.1).
  2. F-8 (LOW): `SPEC-280` nennt `ARCH-NEG-21` und `ARCH-NEG-22` nicht in den Zeilen von
     [LH-QA-15](../../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene) und
     [LH-QA-04](../../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung).
  3. F-9 (INFO): `SPEC-061` (Matrix) und `SPEC-080` (abgelaufene Ausnahme) sind Regel-IDs allein im Prüfaufbau; die
     Spezifikation nennt sie als Regel-ID nicht.
  4. F-10 (INFO): `SPEC-080` nennt keine Obergrenze für das Ablaufdatum einer Ausnahme; für eine unvollständige und
     eine scope-fremde Ausnahme fehlt eine Fixture.
  5. V-6 (INFO): `SPEC-082` fasst `ARCH-NEG-18` als Import; rot macht die Projektkante. In der Sache ist die Fixture
     nachgewiesen (Verifikation, Abschnitt zu N5).
  6. W-1 (LOW): `micrometer-tracing` fehlt in `technik.txt` und `.a-check.yml` unter den produktneutralen Teilen;
     heute nutzt es kein Modul, das erste bekommt `HEX-03` mit Regel-ID.
  7. V-10 (INFO): Ein Befund `HEX-05` an der Grenze trägt die nutzende Klasse allein in `message`; eine Ausnahme kann
     auf den Nutzer nicht zielen.
- **Bewusst stehen gelassen:** V-9 — ohne Wirkung, die Sensor-Beschreibung als Beschreibung des Gates sagt es richtig.
  F-12 (Vorprüfung in jedem Gradle-Lauf) — die Nachschau erwartet keine Aktion.
- **Offen beim Operator — hier nicht entschieden:**
  1. Ob `make architecture-fixtures` in `make gates` bleibt. Im Closure-Lauf auf `c4ec8b5` lief es rund 17 der
     18 min 27 s, unter der Last eines zweiten Gate-Laufs auf demselben Rechner (keine Messung). Es herauszunehmen
     lockert ein Gate und braucht nach AGENTS.md §3.6 eine ADR.
  2. Die Annahme von [ADR-0067](../../adr/0067-port-module-und-domain-modelle.md) und
     [ADR-0068](../../adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md); an der von
     [ADR-0068](../../adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md) hängen die Risiken 2, 9
     und 12. Mit ihr wird die Folgepflicht der ADR fällig (Zeiger in `.a-check.yml` und in der Zeile von
     `make architecture-check` in `harness/README.md` §Sensors, Vermerk der Teilablösung bei
     [ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md) im ADR-Index); einen Träger hat sie
     noch nicht. Beide ADRs hat kein anderer Kontext durchgesehen (Vorbehalt oben).
- **Risiken aus §6:**
  1. Leere Module — **weiter offen:** → `BEO-ALL/waechter-vor-dem-bestand`. Ins Leere läuft die Prüfung nicht mehr
     still: Der Bericht nennt die Prüfmenge (44 Module, 18 Quelldateien, 100 Klassen), ein leerer Modulsatz ist
     Exit 2, Grenze Nr. 1 der Sensor-Beschreibung nennt es, und jede Regel ist an einer Fixture rot. Die Module sind
     aber weiter fast leer, und jede Fixture legt eine einzelne Kante in einen sonst leeren Baum. Formen, die erst
     echter Code bringt, hat kein Lauf gesehen (Kanten aus `inline`-Funktionen, Implementierung über eine abstrakte
     Oberklasse, eine `api`-Kante, die ein Paket der zweiten Rolle transitiv sichtbar macht; Verifikation „Nicht
     geprüft“). Das ändert sich mit dem Code von `wave-002-ports`.
  2. a-check trägt eine angenommene Eigenschaft nicht — **weiter offen:** →
     `BEO-ALL/abweichung-gedeckt-von-proposed-adr`, Trigger: Annahme von
     [ADR-0068](../../adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md) durch den Operator.
     Eingetreten ist es bei der Rolle des Kerns; die übrigen Annahmen trägt der Pin
     ([ADR-0068](../../adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md) §Kontext). Aufgefangen hat
     es kein Folge-Slice und kein Carveout, sondern die Folge-ADR; ob sie gilt, entscheidet die Annahme (wie 9).
  3. Zweite Rolle je Paket — **entfallen:** a-check führt die Pakete `adapter.driving`/`adapter.driven` als eigene
     Schichten, der Bytecode prüft die Kanten in ein Paket der zweiten Rolle auch dort, wo a-check sie nicht sieht
     (Nachschau C2: `HEX-01` aus dem Bytecode); belegt durch `BYTECODE-ZWEITE-ROLLE` und `PAKET-OHNE-ZWEITE-ROLLE`
     (Verifikation, DoD Zeile 2).
  4. Rollentabelle und Spezifikation laufen auseinander — **entfallen:** Der Prüfaufbau hält `rollen.txt` und
     `verzeichnisse.txt` in jedem Lauf gegen die beiden Tabellen in `SPEC-279` Nr. 2; eine Abweichung ist Exit 2
     (`OHNE-ROLLE`, Negativbefund des Reviews). Auseinanderlaufen kann es nicht mehr still.
  5. Modulzuschnitt aus `slice-039` nicht reviewt — **entfallen:** `slice-039` liegt reviewt und verifiziert in
     `done/`. Was sein Review nachzog, F-7 dort und die Folgepflicht aus
     [ADR-0067](../../adr/0067-port-module-und-domain-modelle.md), baut dieser Slice (`ARCH-NEG-21`, `ARCH-NEG-22`;
     Verifikation, Entscheidungs-Konformität).
  6. Quellen und Connectoren an Fachmodulen — **entfallen:** Mit dem Zuschnitt aus `slice-039` liegen
     `IdentitySource` und `ProvisioningTarget` in `open-iam-api`; Connectoren und Quellen hängen allein an Port-Modulen
     und `blf-model` (Negativbefund des Reviews zu `kanten.txt`), das Gate ist auf dem Baum grün, und `ARCH-NEG-22`
     weist einen Connector an `open-iam-provisioning` als `HEX-04` ab.
  7. `HEX-05` trifft `AssignmentGate` und `AccessGate` — **entfallen:** `SPEC-279` Nr. 5 sagt, ein Vertrag, den allein
     Module der Anwendungsschicht untereinander nutzen, ist kein Port; `GEGENPROBE-VERTRAG-FACHMODULE` hält das mit
     Exit 0.
  8. „IAM-Domänenmodul“ in `ARCH-NEG-10` mehrdeutig — **entfallen:** `SPEC-082` fasst `ARCH-NEG-10` als Import „im
     generischen Kern oder in einem IAM-Modul der Anwendungsschicht“; die Fixtures `ARCH-NEG-10-kern` und
     `ARCH-NEG-10-anwendung` decken beide Orte (`HEX-02`).
  9. F-3 — **weiter offen:** → `BEO-ALL/abweichung-gedeckt-von-proposed-adr`, Trigger: Annahme von
     [ADR-0068](../../adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md) durch den Operator. Die
     Umsetzung trägt nicht unabhängig von der Annahme: Bis dahin gilt
     [ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md) (Accepted) im Wortlaut, mit der Rolle
     `domain` für den Kern und der Regel-ID aus Regelname und Rollen, und der Code weicht davon ab. Wird
     [ADR-0068](../../adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md) nicht angenommen, ist die
     a-check-Hälfte des Gates neu zu schneiden; mit `domain` wäre jeder Port-Import des Kerns ein Befund ohne
     Zuordnung (Fitness Function der ADR).
  10. F-5 und F-11 — **entfallen:** Die Erkennung eines Ports am Namen oder an der Nutzung an der Grenze und der Port
      im Domain-Modell sind umgesetzt und belegt (`ARCH-NEG-17-domain`, `HEX05-GRENZE-KOMPOSITION`,
      `HEX05-GRENZE-DOMAIN`, drei Gegenproben; Verifikation P1, P2a, P2b, M-G2). Anders als 9 trägt das unabhängig von
      der Annahme: [ADR-0067](../../adr/0067-port-module-und-domain-modelle.md) löst keine Accepted-ADR ab (Verifikation
      zu AGENTS.md §3.5), und die Regel steht in `SPEC-279` Nr. 5 auf `main`, über der ADR im Rang. Eine Ablehnung wäre
      eine neue Entscheidung über Spezifikation und Zuschnitt aus `slice-039`, kein Rest dieses Slice. Was grün bleibt
      (ein Port ohne Namen, den im Repository nichts außerhalb des Hexagons nutzt), nennt Grenze Nr. 4 der
      Sensor-Beschreibung, und der vierte Trigger der ADR misst es.
  11. N1, Exit 2 statt 1 aus Typmodul und Testkit — **weiter offen:** → `BEO-ALL/werkzeugfehler-statt-befund`, mit den
      Triggern aus [ADR-0068](../../adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md), wie in §6.
      Gezeigt haben es Proben der Nachschau (F2, I), keine Fixture; die ADR akzeptiert es für den heutigen Umfang, und
      zuerst erwartet wird es mit `ARCH-NEG-12` in `wave-002-ports`.
  12. V-2 — **weiter offen:** → `BEO-ALL/abweichung-gedeckt-von-proposed-adr`, Trigger wie 9. Die Kante vom Kern in
      ein Typmodul ist jetzt `HEX-05` mit Exit 1, aus Modulgraph und a-check (`ARCH-NEG-09-typmodul`, Nachtrag der
      Verifikation, MG-3, MG-4). Die a-check-Hälfte steht auf den Rollen der Schichten aus Nr. 1 und 2 derselben ADR,
      also auf der Abweichung aus 9.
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

**Vorgelagert — offene Beobachtungen sichten:** ein Eintrag in `*`, `BEO-ALL/urheberregeln-oeffnen-ketten` (1×). Er
betrifft Regeln zu auslösenden Personen, nicht diesen Gegenstand.

Alle berührten Sub-Areas GF.
