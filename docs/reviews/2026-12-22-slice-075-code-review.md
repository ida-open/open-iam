# Review-Report: slice-075 — 2026-12-22

**Review-Art:** Code — gegen Plan, Entscheidungen und Hard Rules, nicht gegen die DoD.

**Gegenstand:** slice-075, `git diff 616320a91..a44c68b6d`, dazu das Einarbeiten von `main` (`36987819d`)

**Skill:** `.harness/skills/reviewer.md` @ Version 14 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-22

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse. Ein
> `pfad`-Feld auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:**

- Plan slice-075 (§1, §3 Matrix und Satztabelle, §6)
- [ADR-0002](../plan/adr/0002-code-first-objektmodell.md),
  [ADR-0073](../plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md),
  [ADR-0074](../plan/adr/0074-was-architecture-check-von-a-check-uebernimmt.md) (`Accepted` auf `main`),
  [ADR-0117](../plan/adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md),
  [ADR-0155](../plan/adr/0155-vollstaendige-schreiberpruefung-und-ursprung-der-ausnehmung.md)
- [LH-FA-01](../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code),
  [LH-QA-04](../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
  [LH-QA-19](../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung); SPEC-057
  (`SEC-26`), SPEC-076 d), SPEC-081, SPEC-082, SPEC-113 Anm. 2, SPEC-253
- `AGENTS.md` (Hard Rules)

---

## Findings

`TM` steht für `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/architecture`.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Im Kotlin-Provider ist jeder Ausdruck vor `::class.java` erlaubt. `listOf(java.time.Instant.now()::class.java)` und `listOf((1 + 1)::class.java)` bleiben ohne Befund, obwohl sie beim Laden rechnen. Zelle 9 verlangt je einen Befund für einen anderen Aufruf in der Liste. | SPEC-253 Nr. 4 a), [LH-FA-01](../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) Negative | `TM/KotlinTypeSource.kt` · `expression.receiverExpression is KtClassLiteralExpression` | ja, `make test` mit neuem Fall | Wächter-Rand |
| F-2 | LOW | Dieselbe Form wird je nach Sprache und Typart verschieden beurteilt: `-1` ist in Kotlin ein Befund, in einer Java-Aufzählung nicht; ein leerer oder nur zuweisender Konstruktor ist in der Klasse zulässig, im Record ein Befund. Die Spezifikation schweigt dazu. | [LH-FA-01](../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) d), SPEC-253 Nr. 1 | `TM/KotlinTypeSource.kt` · `is KtConstantExpression -> true`; `TM/JavaTypeSource.kt` · `owner.kind != Tree.Kind.RECORD` | ja, `make test` mit neuem Fall | Festlegung fehlt in der Spezifikation |
| F-3 | LOW | Die Sensor-Beschreibung sagt, der Test melde `pfad:zeile: ARCH-NEG-12`, aber nicht wo. Die Konsole von `make test` nennt nur den Fall und den Pfad des Berichts. | `AGENTS.md` §4 | `harness/sensors/test.md` · „meldet jede Stelle mit ausführbarem Code als“ | nein | Ort der Meldung nicht genannt |

### Vorschläge

**F-1.** In `isTypeName` steht vor `::class` nur ein Name:

```kotlin
expression is KtDotQualifiedExpression &&
    qualifiedName((expression.receiverExpression as? KtClassLiteralExpression)?.receiverExpression) != null &&
    expression.selectorExpression?.text == "java" || qualifiedName(expression) != null
```

Dazu eine Klasse in `Jeder weitere Inhalt des Kotlin-Providers ist ein Befund` mit `listOf(load()::class.java)`. In der
Wegwerfkopie wird die Form damit rot; `A::class.java` und `x.B::class.java` bleiben ohne Befund.

**F-2.** Vorschlag für den Architect, als neuer Punkt e) von SPEC-253 Nr. 1:

> e) **Formen ohne Logik:** Zulässig sind als Standardwert eines Parameters, als Argument einer Konstanten einer
> Aufzählung und als Argument eines Konstruktoraufrufs nur ein Literal, eine Zahl auch mit Vorzeichen, `null` und eine
> Konstante einer Aufzählung desselben Typmoduls, als Argument eines Konstruktoraufrufs auch ein Parameter des
> aufrufenden Konstruktors. Ein Java-Konstruktor, auch der eines Records, ist zulässig, wenn sein Rumpf leer ist oder
> allein Parameter den Feldern gleichen Namens zuweist (`this.x = x`). Der Provider in Java setzt `getTypes` mit
> `return List.of(…)` als einziger Anweisung um. Jede andere Form mit Aufruf, Operator, Initialisierer oder Rumpf
> verletzt `ARCH-NEG-12`, ebenso eine Methode mit `external` oder `native` und ein Feld mit Initialisierer außerhalb
> der Liste des Providers, auch `const` und `static final`.

SPEC-082 braucht dafür keinen eigenen Satz; sie verweist auf SPEC-253 Nr. 1.

**F-3.** Satz für `harness/sensors/test.md`: „Bei Rot nennt die Konsole den Fall und den Pfad des Berichts; die Zeilen
`pfad:zeile: ARCH-NEG-12` stehen in der Fehlermeldung des Falls im Testbericht des Tasks `writerFitness`.“

## Antworten auf die Fragen des Auftrags

**1. Falsch grün und falsch rot.** Falsch grün ist F-1. Ein Alias (`import kotlin.io.println as listOf`) geht ebenfalls
durch; ihn weist die geschlossene Importliste nach SPEC-076 d) ab, sobald
[ADR-0074](../plan/adr/0074-was-architecture-check-von-a-check-uebernimmt.md) umgesetzt ist. `other.State.ON` neben
einer gleichnamigen Aufzählung des Moduls ist in `harness/sensors/test.md` als Grenze genannt. Falsch rot sind die
Formen
aus F-2, dazu ein weitergereichter Parameter (`: Base(a)`, `this(a, null)`, `super(x)`), `super()`, ein Literal in
Klammern und eine einzeln importierte Aufzählungskonstante. Keine davon kommt im Bestand vor.

**2. Offene Formen.**

| Form | Herleitung | Ergebnis |
|---|---|---|
| negatives Literal | [LH-FA-01](../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) d) lässt Daten zu und verbietet Berechnungen; `-1` ist ein Wert. Die Spezifikation schweigt | zulässig; der Architect legt es fest (F-2) |
| Java-Feld mit Literal, auch `static final` | SPEC-253 Nr. 4 g) (3): Ein Feld ohne Parameter gleichen Namens macht die Klasse ungültig; Nr. 1 a) lässt nur Typdeklarationen, Annotationen und Datenklassen zu | Befund richtig; für `static final` und Aufzählungen stellt der Wortlaut zu F-2 es klar |
| leerer Java-Konstruktor | Er führt nichts aus; Nr. 4 g) (2) setzt Konstruktoren mit Zuweisung bei Java-Klassen voraus. Für den Record gibt es keinen Grund zur Ausnahme | zulässig, auch im Record; der Architect legt es fest (F-2) |
| `external`, `native` | Kein Rumpf in der Quelle, aber ausführbarer Code; [LH-FA-01](../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) Negative verbietet ausführbare Logik | Befund richtig; Wortlaut in F-2 |

Der Merge muss darauf nicht warten: Der Prüfer ist bei diesen Formen zu streng, nicht zu locker, und der Bestand führt
keine. Bis zur Festlegung bleibt die Frage in §6 des Plans.

**3. Konsole.** Das genügt. [LH-FA-01](../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) verlangt
eine nachvollziehbare Verletzung: Der Build ist rot, die Konsole nennt
Fall und Bericht, der Bericht Pfad, Zeile und Regel.
[LH-QA-19](../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung) verlangt keine
Form der Meldung, und SPEC-081 legt die
Textzeile je Befund nur für `architecture-check` fest. Es fehlt allein der Hinweis aus F-3.

**4. Verschobener Leser.** `readManifest` und die Typen sind wortgleich, nur `private` wurde `internal`. Die drei Fälle
von `WriterFitnessTest` sind unverändert und im Lauf bestanden.

## Einarbeiten von main und [ADR-0074](../plan/adr/0074-was-architecture-check-von-a-check-uebernimmt.md)

- **Inhalt passt.** [ADR-0074](../plan/adr/0074-was-architecture-check-von-a-check-uebernimmt.md) Nr. 7 b) nennt genau
  diesen Test: Mit ihm auf dem Hauptzweig ist der Teil Logik gemindert.
  Den Trigger, der in SPEC-082 für `-12` entfällt, führt die ADR dort weiter. `THR-031` bleibt `OPEN`: `SEC-26` (a)
  verlangt auch den Befund an der geschlossenen Importliste, und die kommt erst mit der Umsetzung der ADR.
- **Zwei Konflikte, beide in `spec/specification.md`.** Bei beiden bleiben beide Seiten:
  1. SPEC-082, Absatz „Beispiele der Architekturregeln“:

     > Halten verschiedene Zeilen der Konfiguration verschiedene Formen eines Falls, steht je Form ein Beispiel.
     > Die beiden Fälle `ARCH-NEG-41` und `ARCH-NEG-42` laufen in der oben bestimmten Prüfung in `make test`, der Teil
     > Logik von `ARCH-NEG-12` im Test nach SPEC-253 Nr. 1 b), alle übrigen Fälle dieser Tabelle in
     > `architecture-check`:

  2. Historie: erst die Zeilen von `main`, danach die Zeile „Logik in Typmodulen“.
- **Ohne Konflikt richtig zusammengeführt:** SPEC-076 d), SPEC-082 (Absatz zu dem, was `architecture-check` nicht
  abweist) und SPEC-253 Nr. 1 a) und b).
- **Plan:** §1 nennt [ADR-0074](../plan/adr/0074-was-architecture-check-von-a-check-uebernimmt.md) noch `Proposed`; mit
  dem Merge ist sie `Accepted`, und die Meldung an den Architect aus
  „Nachzug der Texte“ entfällt.
- Matrix und Stempel entstehen nach dem Merge neu.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `TM/KotlinTypeSource.kt`, `TM/JavaTypeSource.kt` | 35 eigene Eingaben, ohne Befund außer F-1 und F-2 |
| `TM/TypeModuleLogic.kt`, `TM/SourceManifest.kt`, `TM/WriterFitnessTest.kt` | geprüft, ohne Befund |
| `TM/TypeModuleLogicTest.kt` | Fälle gegen die Matrix gelesen; nur Zelle 9 hat die Lücke F-1 |
| `blf/testing/blf-testing/build.gradle.kts`, `.a-check.yml`, Beispielbaum | geprüft, ohne Befund; der Test läuft nur im ungestempelten Task |
| `spec/specification.md` | geprüft, ohne Befund; gesucht nach „Typmodul“, „Logik“, „bis dahin das Review“, `ARCH-NEG-12`, `SEC-26`, `THR-031` |
| `.harness/skills/reviewer.md`, `harness/` | geprüft, ohne Befund außer F-3 |
| Mutationen und Bestandsprobe des Implementers | Protokolle gelesen: alle rot, Grundstand grün; nicht wiederholt |

Die eigenen Proben liefen mit den vier Dateien des Prüfers in einer Wegwerfkopie, direkt übersetzt mit dem gepinnten
Kotlin-Compiler auf JDK 21. Nicht gefahren: `make test`, `make gates`, `make architecture-check`, JDK 25.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 2 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Wächter-Rand · Festlegung fehlt in der Spezifikation · Ort der Meldung nicht genannt

## Verdikt

**Merge-blockierend:** ja, allein F-1. F-2 und F-3 blockieren nicht.

**Übergabe:** F-1 und F-3 gehen an den Implementer, F-2 an den Architect. Die Nachschau prüft allein F-1.

## Nachschau — 2026-12-22, Stand `9419a92f5`

Geprüft: `4e2beab53`, `38e613348`, `e4b83f6d7`, `e95161875`, `f8b00a47c`, `f810738eb`; nicht die Merges von main.

**F-1 ist geschlossen.** `isTypeName` verlangt vor `::class` einen Namen; die Ausnahme gilt allein der überschreibenden
Property `types`. Belegt durch `CallBeforeClass`, `OperatorBeforeClass` und den Fall „unter anderem Namen als types“.
F-2 schließt `SPEC-253` Nr. 1 e), F-3 der Satz zum Ort von Pfad und Zeile in `harness/sensors/test.md`.

### F-4 — Drei Kotlin-Formen gelten als erlaubt, obwohl der Name fremden Code bezeichnet

- **Kategorie:** LOW, nicht blockierend
- **Klasse:** Wächter-Rand, wie F-1: Eine erlaubte Form wird am Text erkannt, nicht an ihrer Herkunft
- **Quelle:** `SPEC-253` Nr. 1 e) (2), (4) und (5); `ARCH-NEG-12`
- **Pfad:** `TM/KotlinTypeSource.kt`, `isProviderList`, `isTypeName`, `isSuperclass`

Jede Probe ließ der Prüfer ohne Befund, sie übersetzte mit Kotlin 2.4.21, und der fremde Code lief beim Anlegen:

| Probe | Was läuft |
|---|---|
| `import foreign.compute as listOf`, Provider mit `listOf(A::class.java)` | die fremde Funktion |
| `import foreign.java`, Provider mit `listOf(A::class.java)` | der Getter der fremden Erweiterung `java` |
| `import foreign.Timer`, `class X : Timer("x") { class Timer }` | der Konstruktor der fremden Oberklasse |

Alle drei brauchen einen umbenennenden, gleichnamigen Import oder einen gleichnamigen inneren Typ. Im Bestand steht
keiner, und im Review fällt er auf; darum LOW.

**Vorschlag**, in der Wegwerfkopie erprobt (alle drei rot, zulässige Gegenprobe und Bestand grün):

- `isProviderList` verlangt, dass kein Import den Namen `listOf` oder `java` an etwas anderes als
  `kotlin.collections.listOf` und `kotlin.jvm.java` bindet.
- `isSuperclass` übergibt `enclosing(entry.parent.parent)`: Die eigene Klasse gehört nicht zum Bereich ihrer
  Oberklasse. Der Java-Prüfer macht es schon so; dieselbe Probe in Java ist dort ein Befund.
- Je Form ein roter Fall.

**Abdeckung der Klasse:** Die übrigen am Namen erkannten Stellen sind `TypeModuleProvider` (Kotlin und Java), `List`
(Java), Oberklasse (Java) und Aufzählungskonstante. Die ersten drei prüfen Import oder vollständigen Namen; für die
Konstante gilt der nächste Abschnitt. Ein Import aller Namen eines fremden Pakets, das selbst `listOf` oder `java`
führt, bleibt ohne Auflösung unerkannt und gehört als Grenze in die Sensor-Beschreibung.

### Antworten

- **Geerbte Property verdeckt eine importierte Konstante:** hinnehmbare Grenze. Eine Property des Moduls mit
  Initialisierer oder Getter-Rumpf ist selbst ein Befund. Code läuft nur, wenn ein Interface außerhalb des Moduls den
  Getter mitbringt; die Probe `companion object : foreign.HasOn` mit `val s: State = ON` zeigt das. Typmodule hängen
  nach `.a-check.yml` allein an `blf-api`. Dort hat ein Interface einen Getter mit Rumpf,
  `TypedInitializationParticipant.obligations`, eine Liste und keine Aufzählungskonstante.
  Die Grenze steht noch nicht in
  `harness/sensors/test.md`. Vorschlag: „Nicht erkannt wird eine Property, die ein Typ aus einer anderen Datei oder von
  außerhalb des Moduls vererbt und die eine gleichnamige importierte Aufzählungskonstante verdeckt.“
- **Drei Fehlalarme:** Die Beschreibung als Grenze genügt. Sie melden zu viel, nicht zu wenig, und jede Form lässt
  sich anders schreiben. Der Bestand ist ohne Befund.
- **`Basis((a))`:** richtig. Klammern ändern den Wert nicht und rufen nichts auf; der Parameter bleibt unverändert.
- **Einbindung der Testklassen:** vollständig. `TypeModule*Test` steht im Einschluss von `writerFitness` und im
  Ausschluss von `test` und `testJdk*`; Sollform und Beispielbaum sind gleich. Vor und nach der Teilung sind es
  dieselben 28 Fallnamen. Der vorhandene Bericht von `writerFitness` zeigt 18 und 10 Fälle, keiner übersprungen.

Eigene Proben: Prüferdateien in einer Wegwerfkopie, direkt übersetzt auf JDK 21. Nicht gefahren: `make test`,
`make gates`, JDK 25.

**Merge-blockierend:** nein. F-4 und die Grenze zur geerbten Property gehen an den Implementer, zu schließen in diesem
Slice; eine weitere Nachschau braucht es dafür nicht.
