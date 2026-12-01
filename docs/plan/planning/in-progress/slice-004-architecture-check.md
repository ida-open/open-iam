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

- [ ] Modulgraph und Importverbote: `ARCH-NEG-01`, `-02`, `-08`, `-09`, `-10`, `-18` und `-21` lassen `make
      architecture-check` mit Exit 1 fehlschlagen; das Target hängt an `GATE_CHECKS`
      ([LH-QA-04](../../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
      [LH-QA-15](../../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene)).
- [ ] Hexagon-Regeln `HEX-01` bis `HEX-05` je Rolle und Paket (`SPEC-279`): `ARCH-NEG-14` bis `-17` und `-22` sind
      rot; ein Modul ohne Rolle ist Exit 2
      ([LH-FA-20](../../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln)).
- [ ] Bericht als JSON und JUnit XML mit Regel-ID, Modul, Datei und verletzter Abhängigkeit; Ausnahmen nur nach
      `SPEC-080`, eine abgelaufene (`ARCH-NEG-06`) blockiert
      ([LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review.
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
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

- Auf leeren Modulen läuft die Importprüfung ins Leere und meldet Grün. — **Ausgang:** bei Closure.
- a-check trägt am gepinnten Stand eine angenommene Eigenschaft nicht. — **Ausgang:** bei Closure.
- Die zweite Rolle je Paket (`SPEC-279` Nr. 2) lässt sich mit dem gewählten Werkzeug nicht prüfen. — **Ausgang:** bei
  Closure.
- Die Rollentabelle im Prüfaufbau und in der Spezifikation laufen auseinander. — **Ausgang:** bei Closure.
- Modulzuschnitt aus `slice-039` noch nicht reviewt; ein HIGH im Review zieht Regeln von `slice-004` nach.
  — **Ausgang:** bei Closure.
- Die Quellen hängen an `open-iam-identity`, die Connectoren an `open-iam-provisioning`; nach `SPEC-110` und
  `SPEC-150` Nr. 1 ist das verboten, und die Modulgraph-Regel wird auf diesem Stand rot. — **Ausgang:** bei Closure.
- `HEX-05` („Ports nur in `blf-api`/`open-iam-api`“) trifft die Schnittstellen `AssignmentGate` und `AccessGate`, die
  die Spezifikation in `open-iam-access` deklariert und `open-iam-governance` aufruft. — **Ausgang:** bei Closure.
- „IAM-Domänenmodul“ in `ARCH-NEG-10` ist mehrdeutig (Fachmodule oder `open-iam-domain`). — **Ausgang:** bei Closure.
- Offen beim Architect: F-3 (a-check-Rolle `app` statt `domain` für den Kern, Regel-ID ohne a-check-Regelname,
  Re-Evaluierungs-Trigger von [ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md)), F-5 (Erkennung
  der Ports am Namen) und F-11 aus dem Review von `slice-004`. — **Ausgang:** entschieden in
  [ADR-0067](../../adr/0067-port-module-und-domain-modelle.md) Nr. 7 (F-5, F-11: Port am Namen oder an der Nutzung an
  der Grenze; ein Port im Domain-Modell ist ein Fall von `HEX-05`) bzw.
  [ADR-0068](../../adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md) (F-3: Rollen der Schichten,
  Regel-ID aus den Rollen beider Enden), beide Proposed; umgesetzt in diesem Slice. Entfällt mit deren Annahme.
- Ein a-check-Befund aus einem Typmodul oder dem Testkit hat keine HEX-Regel und endet als Werkzeugfehler (Exit 2
  statt 1, akzeptiert in [ADR-0068](../../adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md)). —
  **Ausgang:** weiter offen; Trigger aus der ADR: eine Negativfixture endet mit Exit 2 statt 1, erwartet mit
  `ARCH-NEG-12`; ein Modul erreicht ein Typmodul über eine erlaubte Kante (eine Zeile in `kanten.txt`); ein Modul mit
  der Rolle Deklaration entsteht, das kein IAM-Modul ist (eine Zeile in `rollen.txt`). Dazu
  gehört Technik ohne Besitzer im Testkit (etwa H2): a-check meldet sie als `tech-leak` ohne HEX-Regel, und für einen
  Werkzeugfehler gibt es keinen Ausnahmeweg nach `SPEC-080` (Nachschau N1).
- Verifikation V-2: Ein Import eines IAM-Typmoduls im Kern endete mit Exit 2 („Befund ohne Zuordnung“, a-check
  `wrong-direction: kern -> iam-types`), nicht mit Exit 1 nach `ARCH-NEG-09`; ebenso Connector → Typmodul. —
  **Ausgang:** entschieden in
  [ADR-0068](../../adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md) Nr. 2 und 3 (Proposed) und
  umgesetzt in diesem Slice (`ARCH-NEG-09-typmodul`, `TYPMODUL-ALS-ZIEL`); geschlossen mit der Annahme der ADR.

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

**Vorgelagert — offene Beobachtungen sichten:** ein Eintrag in `*`, `BEO-ALL/urheberregeln-oeffnen-ketten` (1×). Er
betrifft Regeln zu auslösenden Personen, nicht diesen Gegenstand.

Alle berührten Sub-Areas GF.
