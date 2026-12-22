# Slice slice-075: Test für Logik im Typmodul

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle (Entscheidung des Operators vom 2026-12-22, Drift-Log der
[Roadmap](../in-progress/roadmap.md)).

**Bezug:**
[LH-QA-04](../../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
[LH-FA-01](../../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) (Scope);
[ADR-0002](../../adr/0002-code-first-objektmodell.md),
[ADR-0073](../../adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md).
· Träger der Positionen [LH-FA-01](../../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) Negative
nach [slice-490](../done/wave-015-restabdeckung/slice-490-positionen-des-lastenhefts-ohne-nachweis-traegern-zuordnen.md)
(Klasse Test nach [ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4).

**Berührte Spec-Stellen:** `SPEC-076` · `SPEC-253` · `SPEC-082` — Träger von `SPEC-076` nach slice-491 (Klasse
Test; der Test zu d) wird zuletzt fertig).

**Verantwortlich:** Claude (Implementer), Zweig slice-075.

**Autor:** Claude Code. **Datum:** 2026-12-02, Plan auf den Stand vom 2026-12-22 gebracht.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründung je Punkt.

**Ziel:** Ein Test in `make test` hält, dass ein Typmodul nur Typdeklarationen, Annotationen und reine Datenklassen
enthält: keine Methode mit Rumpf, keinen `init`-Block, keinen Getter mit Rumpf und keine andere Stelle mit ausführbarem
Code (`SPEC-253` Nr. 1 a) und b)). Ausgenommen sind der erzeugte Code und der Provider in der Form von `SPEC-253`
Nr. 4 a). `architecture-check` sieht allein Abhängigkeiten und Namen (`SPEC-076` d)); die Logik prüft
`TypeModuleLogicTest`.

**Geprüfte Menge:** jedes Modul mit Verzeichnis unter `iam/types/`, heute `open-iam-identity-types`,
`open-iam-access-types` und `open-iam-provisioning-types`, alle in Kotlin.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Abhängigkeiten und Sperrliste der Typmodule — `architecture-check` hält sie schon. Deshalb braucht der Slice
  [ADR-0074](../../adr/0074-was-architecture-check-von-a-check-uebernimmt.md) nicht: Sie entscheidet, was a-check
  prüft, und lässt die Logik beim Test (Nr. 7 b)).
- Logik in anderen Modulen — `HEX-06` ist eine andere Regel mit eigener Prüfung.
- Prozessor `blf-type-processor` und Umbau des Providers auf erzeugte Beschreibungen
  ([ADR-0133](../../adr/0133-selbstbeschreibende-typmodule-und-mitgelieferte-angaben-zum-nativen-image.md)) —
  eigener Bau. Der Test kennt schon beide Formen der Liste im Provider und nimmt erzeugten Code unter `build/` aus.
- Die Erweiterung `ReferenceIdentityTypes` der Referenzanwendung — sie liegt nicht in einem Typmodul; der Umzug gehört
  zu [slice-605](../open/slice-605-typmodul-der-referenzanwendung-als-eigene-bibliothek.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Ein Test über die Hauptquellen aller Typmodule weist jede Stelle mit ausführbarem Code nach der Matrix in §3 ab
      und meldet sie als `pfad:zeile: ARCH-NEG-12`; je Zelle ein Fall, rot unter der dort genannten Mutation. Die drei
      Typmodule des Bestands sind ohne Befund.
- [x] Der Test läuft ungestempelt in jedem `make test`
      ([ADR-0073](../../adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 3 a),
      [ADR-0002](../../adr/0002-code-first-objektmodell.md) §Fitness Function); ein Fall belegt, dass er jedes Modul
      unter `iam/types/` und jede seiner Quelldateien liest, und dass eine leere Modulmenge und eine fehlende oder
      unlesbare Quelle ihn rot machen.
- [x] Mit dem Test entfallen die Sätze, die die Regel dem Review geben, an den Stellen aus §3 „Nachzug der Texte“ und
      die Nennung der Logik im Typmodul im Reviewer-Skill; die Zusage von
      [LH-FA-01](../../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) („schlägt der Build mit
      nachvollziehbarer Verletzung fehl“) ist damit gehalten.
- [x] Tags: [LH-FA-01](../../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) Negative (Logik im
      Typmodul), `SPEC-076` d), `SPEC-253` Nr. 1 und `SPEC-082` tragen je mindestens einen bestandenen Fall, dessen
      `@spec`-Tag sie nennt und der ihren Wortlaut prüft; die mit `make spec-abdeckung` erzeugte
      [Matrix](../../../developer/spec-abdeckung.md#ohne-nachweis) führt keine davon unter „Ohne Nachweis“.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure die E2E-Targets nach Nr. 1 dort,
      und §7 nennt Exit und Commit. Nach §3 ändert er keinen.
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
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/architecture/` | neu | `TypeModuleLogicTest` und `TypeModuleValueTest` (gestellte Module in `TypeModuleFixture.kt`) mit Prüfer (`TypeModuleLogic.kt`, je Sprache ein Leser in `KotlinTypeSource.kt` und `JavaTypeSource.kt`, Namen des Moduls in `ModuleNames.kt`); liest das Manifest der Hauptquellsätze, das `writerFitnessManifest` schon schreibt |
| `SourceManifest.kt` und `WriterFitnessTest.kt` daneben | update | Leser und Typen des Manifests stehen in einer eigenen Datei, beide Tests nutzen sie; kein Fall ändert sich |
| `blf/testing/blf-testing/build.gradle.kts` | update | `testImplementation(libs.kotlin.compiler.embeddable)`; der ungestempelte Task `writerFitness` nimmt beide Klassen über `TypeModule*Test` auf, die gestempelten Test-Tasks lassen sie aus |
| `.a-check.yml`, `tools/repo/architecture/beispiele/baum/blf/testing/blf-testing/build.gradle.kts` | update | Allowlist der Build-Datei von `blf-testing` und ihr Beispiel folgen den geänderten Anweisungen |
| `spec/specification.md` | update | „Nachzug der Texte“ unten, dazu eine Zeile der Historie |
| `.harness/skills/reviewer.md` | update | Punkt „Regel, die kein Gate hält“ ohne die Logik im Typmodul |
| `harness/sensors/architecture-check.md`, `harness/sensors/test.md`, Zeile `make test` in `harness/README.md` | update | Grenze Nr. 3 und Schlussabsatz nennen den Test; der Abschnitt zum ungestempelten Lauf führt ihn |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix nach `make spec-abdeckung`; Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |

**Werkzeug zum Lesen.** Kotlin liest der Syntaxbaum aus `kotlin-compiler-embeddable` in der gepinnten Version von
Kotlin (`gradle/libs.versions.toml`). Das Artefakt und alles, was es nach sich zieht, stehen mit Prüfsumme in
`gradle/verification-metadata.xml`, es kommt also keine Komponente dazu (`AGENTS.md` §3.1) und keine ADR davor. Probe
des Planners am 2026-12-22 auf JDK 21: Der Syntaxbaum einer Datei mit `init`-Block, Getter, Delegat, Methode, Funktion
der Dateiebene und Aufruf im Standardwert zeigt jede dieser Stellen, und beide Dateien von `open-iam-access-types` sind
lesbar. `KotlinCoreEnvironment` verlangt in dieser Version vorher
`setExtensionsStorage(…, CompilerPluginRegistrar.ExtensionStorage())` in der `CompilerConfiguration`. Java liest
`JavacTask.parse` des JDK, wie in `ManifestStructureTest`. Den Leser bestimmt die Dateiendung, nicht die Quellart des
Manifests; eine Datei, die dort unter zwei Quellarten steht, wird einmal geprüft.

**Ort.** `blf-testing` hängt weiter von keinem IAM-Modul ab (`SPEC-076` h)): Der Test liest Dateien, wie der
Schreiber-Test daneben. In den Typmodulen selbst und in `open-iam-testing` lässt die Spezifikation keine weitere Kante
zu; in `referenzanwendung` löste jede Änderung alle E2E-Targets aus.

### Matrix

Teststufe jeder Zelle ist Unit (`make test`, ungestempelt). Die Eingänge der Zellen 1 bis 14 und 17 bis 27 stellt der
Test; sie durchlaufen denselben Prüfer wie der Bestand.

| Zelle | Eingang | Ausgang | Rote Mutation |
|---|---|---|---|
| 1 | Kotlin: Methode mit Block und mit Ausdruck als Rumpf, in Klasse, Aufzählung und begleitendem Objekt | je ein Befund | Prüfung sieht nur Blockrümpfe |
| 2 | Kotlin: Funktion und Eigenschaft der Dateiebene | je ein Befund | Suche beginnt erst in Klassen |
| 3 | Kotlin: `init`-Block; sekundärer Konstruktor, dessen Rumpf etwas aufruft | je ein Befund | `init` bzw. Konstruktor übergangen |
| 4 | Kotlin: Getter und Setter mit Rumpf | je ein Befund | Getter übergangen |
| 5 | Kotlin: Eigenschaft im Klassenrumpf mit Initialisierer oder Delegat | je ein Befund | Initialisierer bzw. Delegat übergangen |
| 6 | Kotlin: Standardwert eines Parameters, Argument des Oberklassenkonstruktors oder einer Konstanten mit Aufruf oder Operator | je ein Befund | Ausdrücke im Kopf übergangen |
| 7 | Kotlin: `data class` und Klasse ohne Felder mit Annotationen, Aufzählung ohne Rumpf | kein Befund | jeder Ausdruck in einer Annotation ist Befund |
| 8 | Provider mit `listOf(X::class.java, …)` und mit `listOf` über Namen erzeugter Beschreibungen | kein Befund | Ausnahme des Providers entfernt |
| 9 | Provider mit einem anderen Aufruf in der Liste, einer zweiten Eigenschaft, einer Methode mit Rumpf | je ein Befund | Ausnahme gilt der ganzen Klasse |
| 10 | Klasse mit der Liste eines Providers, die `TypeModuleProvider` nicht umsetzt | ein Befund | Ausnahme hängt nicht am Provider |
| 11 | Java: Methode mit Rumpf, statischer und Instanz-Initialisierer, Feld mit Aufruf, Rumpf eines Record-Konstruktors | je ein Befund | Java-Dateien übergangen |
| 12 | Java: Record; Klasse mit privaten Feldern, deren Konstruktor allein `this.x = x` setzt; Provider, dessen `getTypes` allein `List.of(…)` zurückgibt | kein Befund | jeder Konstruktorrumpf ist Befund |
| 13 | Java: Konstruktor, der einen Wert berechnet | ein Befund | jeder Konstruktorrumpf ist erlaubt |
| 14 | Datei mit Syntaxfehler; fehlende und unlesbare Datei; Modul ohne Kotlin- und ohne Java-Quelldatei (ein einzelner leerer Quellsatz ist zulässig) | der Test ist rot | Fehler der Datei gefangen |
| 15 | Bestand: Menge der geprüften Module nicht leer und gleich den Verzeichnissen mit Build-Datei unter `iam/types/`, je Modul mindestens eine Kotlin- oder Java-Quelldatei, geprüfte Dateien gleich den ermittelten | kein Befund, Mengen gleich | ein Modul aus der Menge genommen |
| 16 | Datei derselben Form wie Zelle 1 unter `build/` des Moduls | kein Befund, nicht unter den geprüften | Ausnahme für `build/` entfernt |
| 17 | Leere Modulmenge auf beiden Seiten; Verzeichnis mit Build-Datei, das im Manifest fehlt | der Test ist rot | Prüfung auf die leere Menge bzw. der Vergleich entfernt |
| 18 | Kotlin: `-1`, `+1.5`, Literal und Konstante in Klammern, einzeln, unter anderem Namen und mit `*` importierte Aufzählungskonstante, als Standardwert und Argument | kein Befund | Klammer, Vorzeichen bzw. Import nicht aufgelöst |
| 19 | Kotlin: Standardwert `1 + 1`, `f()`, `"a$a"`, `-f()`, `-a`, `-(-1)`, `!true`, `a`, `x.Y.wert`; Konstante außerhalb des Moduls; Konstante, die ein Parameter oder eine Property verdeckt | je ein Befund | jeder Name, jedes Vorzeichen, jeder Operator gilt als fest |
| 20 | Kotlin: `: Basis(a)`, `this(a, null)`, `super(a)`, `super()` mit Parameter oder festem Wert; leerer und zuweisender Rumpf; Oberklasse `Any`, `Object`, generisch, verschachtelt | kein Befund | Parameter, Rumpf bzw. Oberklasse abgewiesen |
| 21 | Kotlin: Argument `a + 1`, `f(a)`, `-a`, `*a`, `a.first`, Name, der kein Parameter dieses Konstruktors ist | je ein Befund | jeder Name bzw. jedes Argument gilt als Parameter |
| 22 | Kotlin: Rumpf mit `this.a = b`, `this.x = x + 1`, `+=`, fremdem Empfänger, weiterer Anweisung | je ein Befund | Name des Felds bzw. rechte Seite ungeprüft |
| 23 | Oberklasse außerhalb des Typmoduls, in Kotlin voll benannt, importiert, unter dem Namen `Any` importiert, über `*`, am Objekt, bei sekundärem Konstruktor und neben einem gleichnamigen inneren Typ; in Java mit und ohne Konstruktor | je ein Befund | Prüfung der Oberklasse entfernt; die Klasse selbst zählt zum Bereich |
| 24 | Java: `this(…)`, `super(…)`, `super()` mit Parameter oder festem Wert, leerer und zuweisender Rumpf, in Klasse, Record und Aufzählung | kein Befund | Record bzw. Aufruf abgewiesen |
| 25 | Java: Argument oder Rumpf wie in 21 und 22, auch im Record und in der Aufzählungskonstanten; Konstante, die ein Feld verdeckt | je ein Befund | Argumente bzw. Rumpf ungeprüft |
| 26 | `external` an Methode und Getter, `native`; `val` mit Literal, `const val`, `static final` | je ein Befund | `external` bzw. fester Wert am Feld erlaubt |
| 27 | Provider: überschreibende Property mit anderem Namen als `types`; `types` ohne `override`; Import, der `listOf` oder `java` an fremden Code bindet. Java: `List` oder `TypeModuleProvider` aus einem fremden Paket importiert | je ein Befund | Name, `override` bzw. Import ungeprüft |

Fester Wert, Aufruf und Rumpf eines Konstruktors folgen `SPEC-253` Nr. 1 e); die Zellen 18 bis 27 halten beide Seiten
der Grenze.

Zusätzlich zur Matrix einmal am Bestand: `val doppelt: Int get() = 2` in `OrgUnit`, in einer Wegwerfkopie, macht
`make test` rot mit Pfad und Zeile; dieselbe Probe nach einem grünen Lauf belegt, dass kein Stempel ihn überspringt.

### Satztabelle

| Satz | Träger |
|---|---|
| `SPEC-253` Nr. 1 a) „ausschließlich Typdeklarationen, Annotationen und reine Datenklassen“ | Zellen 1 bis 7, 11 bis 13, 15 |
| `SPEC-253` Nr. 1 a) „hängt nur von …“ | Ausnahme: hält `architecture-check` (Allowlist, Sperrliste) |
| `SPEC-253` Nr. 1 b) „Methoden mit Rumpf“, „`init`-Blöcke“, „Property-Getter mit Rumpf“ | Zellen 1, 3, 4, 11 |
| `SPEC-253` Nr. 1 b) „ausgenommen die von Compiler und Prozessor erzeugten und der Provider nach Nr. 4“ | Zellen 8, 9, 10, 12, 16 |
| `SPEC-253` Nr. 1 b) Zugriffe auf Datei, Netz, Datenbank, Reflection; Abhängigkeiten | Ausnahme: hält `architecture-check` über die Sperrliste und die Allowlist; ein Zugriff in ausführbarem Code ist zugleich Zelle 1 bis 6 |
| `SPEC-253` Nr. 1 e) (1) fester Wert | Zellen 7, 18, 19 |
| `SPEC-253` Nr. 1 e) (2) Aufruf eines Konstruktors, Oberklasse | Zellen 6, 20, 21, 23, 24, 25 |
| `SPEC-253` Nr. 1 e) (3) Rumpf eines Konstruktors | Zellen 3, 12, 13, 20, 22, 24, 25 |
| `SPEC-253` Nr. 1 e) (4) Provider | Zellen 8, 9, 10, 12, 13, 27 |
| `SPEC-253` Nr. 1 e) (5) Verstoß | Zellen 1 bis 6, 11, 13, 19, 21, 22, 25, 26 |
| `SPEC-253` Nr. 1 e) (6) Annotationen | Zellen 7, 12 |
| `SPEC-253` Nr. 4 a) „in Kotlin als Property mit Initialisierer und ohne Methode mit Rumpf, in Java als Methode allein mit dieser Liste“ | Zellen 8, 9, 12, 13, 27 |
| `SPEC-253` Nr. 4 c) „weder `init`-Blöcke noch Methoden mit Rumpf außer …“ | Zellen 1, 3, 12, 13 |
| `SPEC-076` d) „Logik im Typmodul prüft ein Test“ | Zelle 15 am Bestand, die übrigen als Gegenproben |
| `SPEC-082` `ARCH-NEG-12`, Teil Logik | Zelle 1 mit der Meldung `pfad:zeile: ARCH-NEG-12` |
| [LH-FA-01](../../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) Negative „Logik im Typmodul“: Berechnung | Zellen 1 bis 6; Probe am Bestand |
| dasselbe Kriterium: Zugriff auf Datei, Netz, Datenbank; Abhängigkeit auf ein Adaptermodul | Ausnahme: Bestand, Beispiele zu `ARCH-NEG-12` in `make architecture-fixtures` |
| DoD: ungestempelter Lauf, jedes Modul, jede Datei, Fehler einer Quelle | Zellen 14, 15, 17; Probe am Bestand |
| DoD: Nachzug der Texte | Review; `make docs-check` für die Verweise |

### Nachzug der Texte

Der Implementer ändert die Texte in einem eigenen Commit nach dem grünen Test und vor dem Review. Eine Entscheidung des
Architects braucht das nicht: Die Spezifikation bindet den Teil „bis dahin das Review“ schon an diesen Test, und
[ADR-0002](../../adr/0002-code-first-objektmodell.md) §Konsequenzen lässt die Hinnahme mit ihm enden.

- `SPEC-076` d): „, bis dahin das Review“ entfällt.
- `SPEC-253` Nr. 1 b): „, bis dahin das Review“ entfällt.
- `SPEC-082`, Absatz zu dem, was `architecture-check` nicht abweist: Für den Teil Logik von `ARCH-NEG-12` steht statt
  des fachlichen Reviews der Test in `make test` nach `SPEC-253` Nr. 1 b); „Ein Test kann diese Grenze mindern …“
  entfällt, und die Neubewertung gilt allein noch für `-07`. Der Satz vor der Tabelle der Beispiele nennt den Teil Logik
  von `ARCH-NEG-12` neben `ARCH-NEG-41` und `ARCH-NEG-42`.
- Historie der Spezifikation: eine Zeile, ohne Slice und ohne ADR.
- [ADR-0074](../../adr/0074-was-architecture-check-von-a-check-uebernimmt.md) bleibt unverändert: Nr. 7 b) nennt diesen
  Test als Ende der Hinnahme.

### Überschneidungen mit laufenden Slices

| Slice | Gemeinsam | Umgang |
|---|---|---|
| [slice-566](../in-progress/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md) | Matrix, Stempel, `harness/README.md` | Kein gemeinsamer Quelltext: 566 ändert `blf-model`, `blf-model-tests`, `blf-process`, `blf-engine`, `blf-rules`, `blf-api` und `referenzanwendung`, dieser Slice `blf-testing`. Wer später nach `main` geht, erzeugt Matrix und Stempel nach dem Merge neu |
| [slice-317](../in-progress/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md) | `blf-testing` (andere Dateien), Matrix, Stempel | wie oben |
| [slice-302](../in-progress/slice-302-validierungsregeln-am-objektpfad-anbinden.md) | `harness/README.md`, Sensor-Beschreibungen, Matrix, Stempel | wie oben |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Kein Slice in `in-progress/` nennt in §3 `.harness/skills/reviewer.md`,
`.a-check.yml` oder `blf/testing/blf-testing/build.gradle.kts`. Erfüllt am 2026-12-22: Die Pläne von slice-566,
slice-317 und slice-302 nennen keine davon als Datei, die sie ändern. Die frühere Bedingung ist eingetreten:
[ADR-0002](../../adr/0002-code-first-objektmodell.md) ist `Accepted`, `wave-002-ports` liegt in `done/`, und die drei
Typmodule haben Inhalt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Der Syntaxbaum-Leser braucht eine Komponente, die nicht in
  `gradle/verification-metadata.xml` steht (`make test` endet mit einem Fehler der Prüfsummen); die Wahl gehört dann in
  eine ADR davor.
- `in-progress` → `open` (blockiert): Ein Typmodul des Bestands trägt eine Stelle, die der Test abweist und die die
  Spezifikation nicht eindeutig zulässt oder verbietet; die Festlegung trifft der Architect.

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

- Der Test erkennt ausführbaren Code in einer Form nicht, die die Matrix nicht nennt. Gegenmittel: Der Prüfer führt die
  erlaubten Formen und meldet jede andere — **Ausgang:** eingetreten und erledigt: Das Review fand Formen, die am Namen
  als erlaubt galten (F-1, F-4); beide sind mit rotem Fall geschlossen. Die verbleibenden Grenzen nennt
  `harness/sensors/test.md`.
- `kotlin-compiler-embeddable` bringt auf dem Testklassenpfad von `blf-testing` andere Klassen mit, die bestehende Fälle
  stören — **Ausgang:** entfallen: `make test` und `make contract-test` sind mit dem Compiler auf dem Klassenpfad
  grün, 444 Vertragsfälle aus `blf-testing` eingeschlossen.

**Fragen an den Architect**, beantwortet am 2026-12-22:

- `ReferenceIdentityTypes` steht im Hauptquellsatz der Referenzanwendung. `SPEC-253` Nr. 1 nennt ein Typmodul eine
  eigene Bibliothek, auch das der Anwendung. Antwort: Eine Ausnahme gibt es nicht;
  [slice-605](../open/slice-605-typmodul-der-referenzanwendung-als-eigene-bibliothek.md) zieht die Stelle um.
- Standardwert eines Konstruktorparameters. Antwort: `SPEC-253` Nr. 1 e) (1) und (5); Zellen 18 und 19.
- `getTypes` eines Java-Providers. Antwort: `SPEC-253` Nr. 1 e) (4), Nr. 4 a) und c); Zellen 12 und 13.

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

- **Was hat funktioniert:** Der Test liest alle drei Typmodule in jedem `make test` und findet im Bestand keine Logik.
  Die [Verifikation](../../../reviews/2026-12-22-slice-075-verifikation.md) bestätigt alle Liefer-Punkte; eine Methode
  mit Rumpf im Bestand macht `make test` trotz gültiger Stempel rot, mit Pfad und Zeile.
- **Was ging anders als geplant:** Das [Code-Review](../../../reviews/2026-12-22-slice-075-code-review.md) fand Lücken
  an den erlaubten Formen (F-1, F-4), die Verifikation zwei Prüfungen ohne Fall (V-1). Geschlossen sind sie mit
  `4e2beab53`, `15e603930` und `0f66b05e8`; die Mutationen zu V-1 sind jetzt rot. Zu F-2 fehlte eine Festlegung: Welche
  Formen ein fester Wert, ein Konstruktoraufruf und ein Konstruktorrumpf haben dürfen, steht jetzt in `SPEC-253` Nr. 1
  e), und die Matrix wuchs um die Zellen 18 bis 27.
- **Steering-Loop-Eintrag (geschärfte Regel):** Ein Prüfer, der eine erlaubte Form am Namen erkennt, braucht je Name und
  je Sprache einen roten Fall mit fremder Herkunft. F-1, F-4 und V-1 waren dieselbe Klasse und kamen in drei Runden.
  liegt in: `.harness/skills/reviewer.md` §Klassifikation, „Wächter-Rand“ · seit slice-075
- **Zweiter Eintrag (befristete Regel):** Vor den Schlussläufen übersetzt der Lauf frisch, bis slice-486 die Ursache
  behebt.
  liegt in: `.claude/commands/implement-slice.md` Schritt 18 · seit slice-075
- **Beobachtungs-Register (`../observations/`):** neue Belege in
  [`BEO-ALL/waechter-zusage-gilt-am-rand-nicht`](../observations/BEO-ALL/waechter-zusage-gilt-am-rand-nicht/evidence/slice-075.md)
  und
  [`BEO-ALL/worktree-verdeckt-fehler-des-hauptbaums`](../observations/BEO-ALL/worktree-verdeckt-fehler-des-hauptbaums/evidence/slice-571.md)
  (Fund nach dem Merge von slice-571).
- **Folge-Slices:** keine neuen. Auf diesen Slice warteten
  [slice-078](../in-progress/slice-078-zonenregeln-fuer-audit-pseudonym-schluessel-und-processstepport.md),
  [slice-604](../open/slice-604-schalter-von-a-check-uebernehmen.md) und
  [slice-605](../open/slice-605-typmodul-der-referenzanwendung-als-eigene-bibliothek.md); ihre übrigen Bedingungen
  stehen dort in §4.
- **Risiken aus §6:** eines eingetreten und erledigt, eines entfallen; die Ausgänge stehen dort.

**Laufbelege.** Auf `0f9a12e1f` (mit `main` `6f62bf7f0`) endeten `make test`, `make contract-test` (597 Fälle),
`make integration-test` (5 Einheiten) und `make spec-abdeckung` (0 Befunde, Matrix unverändert) grün. `bb8dfec29` fügt
allein die Stempel und Messdateien dieser Läufe hinzu; darauf endete `make gates` grün, `make stempel-check` nennt keine
offene Einheit. In `writerFitness` sind 33 Fälle bestanden.

**E2E:** kein Lauf. Der Diff gegen `main` enthält keinen Auslöser nach `SPEC-542` Anm. 10 Nr. 7 (Verifikation).

Die drei Paarungen prüft die nächste Wellen-Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/tragende-stelle-ohne-fall` — dieser Slice ist der Fall zu
einer Zusage, die bisher das Review hält.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
