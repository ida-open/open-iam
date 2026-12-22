# ADR-0074: Was `architecture-check` von a-check bis v0.26.0 übernimmt

**Status:** Accepted

**Datum:** 2026-12-02

**Autor:** Claude Code (Architect, w1)

**Supersedes:** [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md), allein in den Stellen, die §Umfang der
Ablösung einzeln mit dem Ausgang „abgelöst“, „geschärft“ oder „beantwortet“ nennt: die Sperrliste der Typmodule
(Nr. 3 c)), die geprüften Schlüssel der Ausnahmefreiheit (Nr. 3 f)), Beispiel 17 und die Zahl der Beispiele (Nr. 4), die
Form des Ausgangs für `THR-031` (Nr. 7), der Prüfaufbau (Modul ohne Schicht), der erste und der vierte
Re-Evaluierungs-Trigger und die Folgepflicht an a-check. Alles Übrige gilt unverändert.

**Bezug:**
[`LH-QA-04`](../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
[`LH-QA-15`](../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
[`LH-QA-19`](../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung),
[`LH-FA-20`](../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln),
[`LH-FA-01`](../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code),
[ADR-0069](0069-a-check-allein-als-architektur-pruefer.md),
[ADR-0068](0068-rollen-der-schichten-und-regel-id-im-architecture-check.md),
[ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md),
[ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md),
[ADR-0063](0063-gepinnte-werkzeuge-und-testumgebungen.md),
[ADR-0133](0133-selbstbeschreibende-typmodule-und-mitgelieferte-angaben-zum-nativen-image.md),
[ADR-0021](0021-workflow-engine.md)

**Schärft:** [`SPEC-076`](../../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check),
[`SPEC-080`](../../../spec/specification.md#spec-080--architektur-ausnahmevertrag),
[`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures),
[`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis),
[`SPEC-253`](../../../spec/specification.md#spec-253--typdeklaration-und-registrierung),
[`SPEC-057`](../../../spec/specification.md#spec-057--security-testkatalog-und-erwartete-orakel),
[`SPEC-113`](../../../spec/specification.md#spec-113--stride-risikoregister),
[`ARC-035`](../../../spec/architecture.md#1-komponenten-übersicht)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR) und §Bedrohung, Grenze, Ausgang.

---

## Kontext

[ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) (Accepted) macht a-check zum einzigen Prüfer von
`make architecture-check` und nennt in §Re-Evaluierungs-Trigger als ersten Punkt: a-check liefert eines der Issues #13,
#14, #15, #16, #17, #18, #19, #20 oder #23. a-check v0.25.0 liefert #14, #15, #16 (teils: ein ausgeschriebener Name
ohne `tech`-Eintrag fehlt), #19 (Teil 1), #20 (für Kotlin), #21 und #23, v0.26.0 dazu #22 und #24; v0.26.0 ist der Pin
(`a-check.mk`). **Der Trigger ist eingetreten; diese ADR beantwortet ihn** für jedes Issue einzeln (Nr. 1). Nicht
geliefert sind #13, #17, #18 und #19 Teil 2.

Die Probe [`belege/0014/a-check-issues/probe-0.25/`](belege/0014/a-check-issues/probe-0.25/README.md) zeigt die Schalter
je Entwurf und am Baum dieses Repositories; die Probe [`belege/0074/`](belege/0074/README.md) ergänzt, was die
Entscheidung braucht und die erste nicht prüft (Beleg-Namen im Folgenden in Backticks). Gemessen:

- Die bestehende `.a-check.yml` ergibt mit v0.26.0 auf dem Baum 0 Befunde (`repo-alt`), ebenso die neue Konfiguration
  nach Nr. 2 (`qualified_names`, `allowed_imports`, `coverage: fail`; `repo-neu`). Die Beispiele 1
  bis 41 behalten ihre Befunde; Beispiel 17 bekommt an derselben Zeile eine zweite (`beispiele-neu`, Nr. 6).
- Dauer eines Laufs am 2026-12-22 (`zeit.txt`, zwölf Läufe je Fall abwechselnd), **unter Fremdlast** (Last 28 bis 32 bei
  20 Kernen; ein ruhiger Rechner stand nicht zur Verfügung): bestehende Konfiguration 5,1 bis 6,5 s (Median 5,6 s), neue
  5,8 bis 8,4 s (Median 6,5 s). Der Baum vom 2026-12-02 braucht unter derselben Last 1,0 bis 1,3 s (Median 1,2 s); auf
  dem ruhigeren Rechner waren es am 2026-12-02 mit v0.25.0 0,3 bis 0,4 s. Der Zuwachs kommt vom Quelltext („Dauer“
  in §Konsequenzen), nicht von dieser ADR.
- `build_edges` beurteilt (gemessen am 2026-12-02 mit v0.25.0) von 1522 Kanten zwischen Modulen, die die Allowlists
  unter `shapes` verbieten, 1175 (77 %); 347 (23 %) liegen innerhalb einer Schicht oder über eine Schichtgrenze, die
  `edges` erlaubt. Der Pin des Plugins, der Alias des Versionskatalogs und die Sollform von `settings.gradle.kts`
  bleiben bei `shapes`. Ohne `modules:` bleiben 30 Kanten unbeurteilt, weil `tools/repo/architecture/beispiele/baum/`
  drei Modulnamen wiederholt; mit `modules:` sind es drei Einträge. Auf den Beispielen meldet `build_edges` B11 und B12
  zusätzlich (Doppelbefund), B14 allein die Allowlist. Beide BOMs brauchen mit `build_edges` eine Schicht
  (`schluessel-ignore-ohne`: `layer-unassigned`). Am heutigen Baum meldet es sechs Kanten aus Testkonfigurationen auf
  die beiden Testkit-Module, die die Allowlists erlauben (`build-edges-repo`).
- `cycles: fail` meldet auf dem Baum nichts, über die Beispiele aber zwei zusätzliche Zeilen (`zyklen-beispiele`): einen
  Kreis `driven -> driving -> driven` aus B08 und B09 und einen Kreis `iam-app -> iam-domain -> kern -> iam-app`, dessen
  Fundstelle eine Projektquelle ist, nicht ein Beispiel. Die Beispiele bilden die verbotenen Kanten, die sie belegen,
  und damit Zyklen.
- `strict: true` meldet auf dem Baum 64 `root-unmatched` (22 Wurzeln für Kotlin, 42 für Java ohne Datei; `strict-repo`),
  weil die Wurzeln vor dem ersten Quelltext eines Moduls eingetragen sind.
- `strings: ignore` an jedem Eintrag unter `constructs` ändert auf dem Baum und an den Beispielen keinen Befund
  (`repo-schalter`, `beispiele-schalter`): Der Bestand hat keinen Fehlbefund in einer Zeichenkette. Reflexion über einen
  Namen als Zeichenkette, im Kern `Class.forName("java.sql.DriverManager")` und im Typmodul
  `loadClass("java.net.Socket")`, ist ohne den Schalter ein Befund und mit ihm keiner (`zeichenkette-neu`,
  `zeichenkette-schalter`).
- `coverage: fail` ohne `build_edges` macht eine gescannte Quelldatei in keiner Schicht zum Befund
  (`abdeckung-ohne-schicht`; ohne den Schalter ein Hinweis auf stderr und Exit 0, `ohne-schicht-ohne-schalter`) und
  ergibt auf dem Baum und den Beispielen keinen Befund (`repo-neu`, `beispiele-neu`). Ein Modul ohne Quelltext
  (beide BOMs, die meisten Connectoren) sieht es nicht; dafür braucht es `build_edges`.
- `qualified_names` gilt für Kotlin allein (`qualified-names-java`: Exit 2). Es sieht einen Namen in einem
  Vorlagen-Ausdruck (`"${…}"`) nicht, den ein Muster unter `constructs` sieht (`java-doppelt`, `K.kt` Zeile 4).
  Ein gepunkteter Ausdruck, der einen Teilstring eines `tech`-Musters trägt, ist eine Kante, auch eine
  Eigenschaftskette (`eigenschaftskette-neu`, Nr. 2 a)).
- Im Scan liegen Java-Dateien (Kern, Domain-Modell, Persistenz). In Java löst a-check einen Import nur gegen
  Java-Wurzeln auf: Der Import einer Kotlin-Klasse der IAM-Anwendungsschicht in einer Java-Datei des Kerns bleibt ohne
  Befund, dieselbe Zeile in Kotlin ist `wrong-direction` (`java-kante`). Das gilt mit und ohne diese ADR.

Vorgaben des Operators wie in [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md): mit a-check auskommen, ein
Framework statt 80 % der Zeit mit Gates; ein Gate ausreichend statt perfekt. Das Lastenheft bleibt, wie es ist; die
Lesart nach [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) Nr. 6 wird an einer Stelle strenger erfüllt
(Name ohne Import hinter einer erlaubten Kante, für Kotlin) und an keiner weicher: Was eine Abhängigkeit im Modul ist —
Import, ausgeschriebener Name, Kante in der Build-Datei —, meldet die neue Konfiguration in jeder Form weiter, die die
bestehende meldet (`java-alt` gegen `java-doppelt`), ebenso einen Namen, den Code nur als Zeichenkette nutzt
(`zeichenkette-alt` gegen `zeichenkette-neu`).

**Bedrohung.** [`SPEC-113`](../../../spec/specification.md#spec-113--stride-risikoregister) führt `THR-031` (Hoch): ein
Typmodul mit eingeschleuster Logik oder mit einer Abhängigkeit auf ein Adaptermodul. Die Grenze ist die Schicht
`iam-types` der Komponente `ARC-035` (`architecture-check`). Von der Sperrliste nach
[ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) Nr. 7 ist mit `allowed_imports` der Teil „Import“ wieder eine
geschlossene Liste; Nr. 7 dieser ADR gibt der Bedrohung ihren Ausgang erneut, getrennt nach den zwei Teilen.

## Entscheidung

Wir wählen **die gezielte Übernahme der Schalter von a-check, die Schärfe mit geringer Pflege bringen —
`qualified_names`, `allowed_imports` und `coverage: fail` ohne `build_edges` —, und lassen `build_edges`, `cycles`,
`strict`, `implements` und `strings: ignore` aus, mit Trigger je Schalter** (Option B). Grund ist die Vorgabe „Framework
vor Gates“: Die drei Schalter schließen akzeptierte Negative oder machen einen stillen Ausfall zum Befund, ohne dass
eine zweite Regelquelle oder eine Lockerung entsteht; sie kosten Rauschen (zwei Befundzeilen für denselben Verstoß, Nr.
2 a)) und ein Beispiel je Schalter mit eigener Zeile. Die übrigen Schalter kosten Pflege oder Beispiele und schließen
kein Negativ, das heute trägt, oder nähmen einen Befund weg. Der Pin ist v0.26.0 (Entscheidung des Operators am
2026-12-02); alle Proben unter `belege/0074/` laufen damit.

1. **Antwort auf den Trigger von [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md), je Issue.** „Übernommen“
   heißt: Nr. 2; „nicht übernommen“: Nr. 3 mit Grund und Trigger; „offen“: Nr. 4.

   | Issue | Geliefert als | Ausgang | Grund |
   |---|---|---|---|
   | #14 (F7, Abdeckung als Befund) | `coverage: fail`, `strict: true` | `coverage` übernommen, `strict` nicht | Nr. 2 c); Nr. 3 c) |
   | #15 (F5, Kanten aus Build-Dateien) | `build_edges` | nicht übernommen | Nr. 3 a) |
   | #16 (F9, Liste je Schicht) | `allowed_imports`, `forbidden_constructs` je Schicht | übernommen, `allowed_imports`; der Name ohne `tech`-Eintrag fehlt (teils) | Nr. 2 b); `forbidden_constructs` für die Pakete verworfen (Alternativen) |
   | #19 Teil 1 (F10, „implementiert“) | `implements` | nicht übernommen | Nr. 3 d) |
   | #19 Teil 2 („ruft auf“, inferierte Typen) | nicht geliefert | offen | Nr. 4 |
   | #20 (F4, Name ohne Import) | `qualified_names: [kotlin]` | übernommen, für Kotlin | Nr. 2 a) |
   | #21 (F6, Zyklen) | `cycles: fail` | nicht übernommen | Nr. 3 b) |
   | #23 (Zeichenkette in `constructs`) | `strings: ignore` | nicht übernommen | Nr. 3 f) |
   | #22 (Treffer im Befund) | Wortlaut von `construct-leak`, ohne Schalter | wirkt mit dem Pin | Nr. 4 |
   | #24 (Zielschicht über Globs mit `**` in der Mitte) | `target_by_file: true` | nicht übernommen | Nr. 4 |
   | #13, #17, #18 | nicht geliefert | offen | Nr. 4 |

2. **Übernommen.** `.a-check.yml` bekommt:
   - a) **`qualified_names: [kotlin]`** zusammen mit `tech`. Ein ausgeschriebener Name ohne `import` ist eine Kante wie
     ein Import, wenn er mit dem `package_base` beginnt oder ein Muster von `tech` trifft. Die vier Einträge unter
     `constructs` für ausgeschriebene Namen der JDK-Technik (`java.sql`, `javax.sql`, `javax.naming`,
     `com.sun.jndi`) **bleiben unverändert**: Sie halten Java, wo a-check `qualified_names` nicht kennt, und in Kotlin
     den Namen in einem Vorlagen-Ausdruck, den `qualified_names` nicht sieht (`java-doppelt`; `java-ohne-eintraege` und
     `java-zone` zeigen, was ohne sie oder mit einer Zone `/src/main/kotlin/` entfiele). Ein Name der JDK-Technik ist in
     Kotlin damit zwei Befundzeilen (`app-impurity` und `construct-leak`); das ist Rauschen, keine Falschmeldung
     (Konsequenzen). Das schließt zwei akzeptierte Negative von
     [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) §Konsequenzen für Kotlin: einen Namen ohne Import zu
     einem Modul hinter einer erlaubten, aber rollenwidrigen Kante (sofern er mit dem `package_base` beginnt) und einen
     ausgeschriebenen Namen jeder anderen Technik aus `tech`. **Bleibt offen:** ein über Zeilen umbrochener Name
     (a-check nennt ihn in einem Hinweis, der den Exit nicht ändert), ein Name ohne `package_base` und ohne
     `tech`-Muster (`java.util.concurrent.Executor`, `typmodul-neu`, `Fqn.kt`), die Namen aus `java.lang`, ein Name in
     einem Vorlagen-Ausdruck für jede Technik außer den vieren (`java-doppelt`, `V.kt`) und in Java jeder Name außer
     den vieren. **Akzeptierte Grenze, Eigenschaftskette:** Ein gepunkteter Ausdruck, dessen Teil ein `tech`-Muster
     als Teilstring trifft, ist eine Kante, auch wenn er keine Abhängigkeit ist: `settings.datadog.datadog`,
     `x.org.h2` und `mydatadogClient.size` ergeben `app-impurity: Application importiert …`
     (`eigenschaftskette-neu`). Warum tragbar: Kern und Fachmodule führen keine Technik, ein Bezeichner mit dem Namen
     einer Technik ist dort selbst ein Hinweis, und die Abhilfe (umbenennen) ist ein sichtbarer Diff; die Muster von
     `tech` sind für Importe schon Teilstrings ohne Wortgrenze. Ein engeres Muster (`^datadog\.` mit
     `match: regex`) hebt die Klasse für dieses eine Muster (`eigenschaftskette-eng`), nicht für `x.org.h2`, und
     änderte, was ein Import trifft; es ist Pflege je Muster. Trigger in §Konsequenzen.
   - b) **`allowed_imports`** an der Schicht `iam-types` der Typmodule. Jeder Import einer Datei der Schicht auf ein
     fremdes Ziel, den kein Eintrag trifft, ist `import-unlisted`; die Sperrliste für Importe ist damit eine
     **geschlossene Liste**. Erlaubt sind genau die Typen von
     [`SPEC-254`](../../../spec/specification.md#spec-254--datentypen-und-typabbildung), die ein Import voraussetzt, je
     Typ ein genauer Eintrag: `java.math.BigDecimal`, `java.time.LocalDate`, `java.time.Instant`, `java.util.UUID` und,
     weil ein Typmodul in Java `List<String>` und `List<Long>` als `java.util.List` importiert, `java.util.List`. **Kein
     Paketpräfix für das JDK:** `java.util.` ließe `java.util.concurrent` zu. Die Liste führt keinen Eintrag aus der
     Kotlin-Standardbibliothek: Jeder Typ aus SPEC-254 ist in Kotlin ohne Import sichtbar (`String`, `Long`, `Int`,
     `Short`, `Boolean`, `List`, `enum class`), und ein ausdrücklicher Import (`kotlin.collections.List`,
     `kotlin.jvm.JvmInline`) ist `import-unlisted`; die Abhilfe ist, ihn zu streichen (`typmodul-liste`). Die
     Abhängigkeit von der Kotlin-Standardbibliothek in der Build-Datei bleibt, die Allowlist kennt sie; eine Datei
     braucht dafür keinen Import. Ein Wildcard-Import (`java.util.*`) ist ebenfalls `import-unlisted`. Dazu kommt das
     Paket `io.github.pt9912.openiam.blf.api.`: In Kotlin ist der Import der Annotationen eine Kante in die Schicht
     `kern-port`, die `edges` erlaubt; in Java löst a-check ihn nicht auf und meldete ihn ohne den Eintrag als
     `import-unlisted` (`typmodul-liste-ohne-api`). Java-Typen über Annotationen sagt
     [`LH-FA-01`](../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) zu; der Eintrag stellt Java
     Kotlin gleich und lässt nichts zu, was `edges` in Kotlin nicht schon zulässt. Aus demselben Grund steht das Paket
     `io.github.pt9912.openiam.iam.types.` in der Liste: Ein Java-Typ, der eine Kotlin-Klasse seines eigenen Typmoduls
     importiert, wäre sonst ein Befund, derselbe Import in Kotlin nicht (`typmodul-liste-ohne-api`). Die Kante zu einem
     anderen Typmodul hält die Allowlist der Build-Datei. Dass ein Typmodul aus `blf-api` allein die Annotationen, den
     Provider und die Beschreibung nutzt
     ([`SPEC-253`](../../../spec/specification.md#spec-253--typdeklaration-und-registrierung)), hält das Review, in
     beiden Sprachen. Jeder weitere Eintrag ist eine Änderung der Regel nach
     [`SPEC-076`](../../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check) d) und braucht
     deren Änderung, keine Ausnahme: Er nimmt keine einzelne Datei aus einer Regel, er ändert, was ein Typmodul darf.
     **Bleibt als Sperrliste in `constructs`** (Zone wie bisher, weil `forbidden_constructs` keine Wortgrenzen
     kennt, Alternativen): die Pakete der Sperrliste für ausgeschriebene Namen ohne Import (`java.io`,
     `java.nio`, `java.net`, `java.lang.reflect`, `java.lang.invoke`, `kotlin.reflect.full`, `jdk`, `sun`, `com.sun`)
     und die Namen aus `java.lang`, die ohne Import Wirkung haben (`Thread`, `Runtime`, `ProcessBuilder`, `System`,
     `ClassLoader`, `Class.forName`). Ein Import auf der Sperrliste ist nun zwei Befunde in einer Zeile
     (`import-unlisted` und `construct-leak`, `typmodul-neu`, `Gesperrt.kt`); das ist Rauschen, kein Fehler.
   - c) **`coverage: fail`** ohne `build_edges`. Eine gescannte Quelldatei, die `.a-check.yml` keiner Schicht zuordnet,
     ist `layer-unassigned` (Exit 1) statt eines Hinweises auf stderr bei Exit 0, den `make gates` nicht zum Fehler
     macht (`abdeckung-ohne-schicht`, `ohne-schicht-ohne-schalter`). Auf dem Baum und den Beispielen ergibt der Schalter
     keinen Befund, und es entsteht kein Doppelbefund, keine Pflege unter `modules:` und keine Schicht für die BOMs
     (`repo-neu`, `beispiele-neu`). **Grenzen, die bleiben:** Ein Modul ohne Quelltext sieht der Schalter nicht (dafür
     bräuchte er `build_edges`, Nr. 3 a)), ebenso eine fehlende Wurzel unter `resolution`; eine Kante aus Plugin oder
     Versionskatalog sieht auch `build_edges` nicht. Der Hinweis von a-check nennt als Abhilfe auch `exclude`; das ist
     nach [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) Nr. 3 f) eine Ausnahme, wenn es ein
     Modulverzeichnis trifft, und bleibt im Review.
3. **Nicht übernommen.** `.a-check.yml` bleibt in diesen Punkten, wie sie ist.
   - a) **`build_edges`.** `shapes` bleibt die einzige Quelle für Build-Dateien: Es hält die Matrix je Modul, die feiner
     ist als jede Schicht (347 der 1522 verbotenen Paare), den Pin des Plugins, den Alias des Versionskatalogs und, mit
     `mode: exact`, die Sollform von `settings.gradle.kts`, die `build_edges` nicht liest. Wer ein Modul oder eine Kante
     hinzufügt, ändert allein die Allowlist unter `shapes` und die Sollform; die 30 unbeurteilten Kanten ohne
     `modules:`-Einträge zeigen, dass `build_edges` die Allowlisten nicht überflüssig macht, sondern eine zweite
     Pflegestelle mit eigenen Einträgen (`modules:`, Schicht für die BOMs, Wurzel unter `composition_root`) und
     Doppelbefunden (B11, B12) danebenstellt. Gewinn wäre die Kante samt Zeile statt des Blocks im Befund und die
     Abdeckung für Module ohne Quelltext; der Befund nennt heute Datei, Zeile und Block, und das Lastenheft verlangt
     nicht mehr. Eine Übernahme entscheidet zugleich über `ignore_configurations`, den Schlüssel von `build_edges`, der
     Konfigurationen aus der Prüfung nimmt (Nr. 5). **Trigger:** ein Fall, in dem die Allowlist einer Build-Datei eine
     erlaubte Kante nicht ausdrücken kann, die `edges` ausdrückt; oder a-check beurteilt Kanten innerhalb einer Schicht
     (Release-Notes beim Wechsel des Pins).
   - b) **`cycles: fail`.** Die Beispiele bilden selbst Zyklen: Über sie meldet der Schalter zwei zusätzliche Zeilen,
     und die zweite hat eine Projektquelle als Fundstelle (`zyklen-beispiele`). Eine
     Projektquelle ist nach [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 4 b) kein Eingang des
     Fixture-Satzes: Nach einer Änderung dieser Zeile bliebe der Stempel `PASS` mit falscher erwarteter Menge. Das ist
     der tragende Grund; ein zweiter Lauf ohne diese Beispiele widerspräche zusätzlich
     [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) Nr. 4. Auf dem Baum trüge der Schalter allein bei
     zyklischen `edges`: Bei azyklischen `edges` braucht jeder Zyklus eine verbotene Kante, die `wrong-direction` schon
     meldet (`zyklen-repo`, Exit 0). `ARCH-NEG-02` belegt Beispiel 11 an der Allowlist; Zyklen innerhalb einer Schicht
     beurteilt der Schalter nicht. **Trigger:** ein Review findet einen Zyklus zwischen Schichten über erlaubte Kanten,
     den kein Gate gemeldet hat (ein Fall).
   - c) **`strict: true`** bei `resolution.*.roots`. Heute nicht tragbar: 64 `root-unmatched`, weil die Wurzeln vor dem
     ersten Quelltext eingetragen sind (Kopplung in `.a-check.yml`). **Trigger:** eine Probe mit `strict: true` meldet
     auf dem Baum keinen `root-unmatched` (Messgröße: ein Lauf).
   - d) **`implements`** (`HEX-05` „implementiert“,
     [`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis) Nr. 5). Die Probe `f10`
     in `probe-0.25` läuft; die Ablehnung gründet auf der Spezifikation: Nr. 5 weist die Nutzung an der Grenze — eine
     Klasse außerhalb des Hexagons implementiert eine Schnittstelle des Hexagons — dem Review zu und
     `architecture-check` allein den Namen aus Nr. 1. `implements` änderte diese Zuweisung; das ist eine Entscheidung
     über SPEC-279, kein Schalter, und eine Regel ohne Fall im Bestand: Sie entsteht mit ihrem Beispiel in dem Slice,
     der sie baut (Nr. 6); die zweiten Rollen (zehn Pakete `adapter.driving` in Kern und Anwendungsschicht) sind nicht
     geprobt. **Trigger:** eine Klasse außerhalb des Hexagons implementiert eine Schnittstelle der Anwendungsschicht
     oder des Kerns, ohne dass das Review sie fand (ein Fall).
   - e) **`ignore_configurations` und `acknowledge`** sind Schlüssel, die eine Konfiguration oder einen Hinweis aus der
     Prüfung nehmen. Sie gehören zu keinem übernommenen Schalter; sie sind eine Ausnahme im Sinn von
     [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) Nr. 3 f) und der Aufruf weist sie ab (Nr. 5).
   - f) **`strings: ignore`** bekommt kein weiterer Eintrag unter `constructs`. Der Schalter behebt einen Fehlbefund,
     den der Bestand nicht hat, und nähme dafür Befunde weg: Reflexion auf JDK-Technik und auf ein Paket der zweiten
     Rolle im Kern, auf das Netz im Typmodul (`zeichenkette-schalter`). Das wäre eine Lockerung nach `AGENTS.md` §3.6
     ohne Anlass. Die Einträge zu `ARCH-NEG-29`, `-30` und `-40` tragen ihn schon und behalten ihn, weil
     [`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures) eine Zeichenkette dort
     ausdrücklich ohne Befund lässt. Der Eintrag zu `ARCH-NEG-43`
     ([ADR-0133](0133-selbstbeschreibende-typmodule-und-mitgelieferte-angaben-zum-nativen-image.md),
     [`SPEC-076`](../../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check) i)) steht noch
     nicht in `.a-check.yml`; wer ihn baut, setzt den Schalter dort nicht, denn er sucht auch `"sslfactory"` und
     `"socketFactory"` (`literal-ohne`, `literal-mit`). **Trigger:** ein Fehlbefund in einer Zeichenkette im Bestand
     oder in einem Diff (ein Fall); dann entscheidet eine Folge-ADR allein für den betroffenen Eintrag.
4. **Mit v0.26.0 geliefert und nicht geliefert.** #22 wirkt ohne Schalter: `construct-leak` nennt den Treffer, Befund
   und Exit bleiben. #24 (`target_by_file`) wird nicht übernommen: Die Kante in ein Paket der zweiten Rolle hält das
   Muster `\.adapter\.driv(ing|en)\.` unter `constructs`, belegt durch Beispiel 19. **Trigger:** ein Import in ein
   solches Paket, den das Muster nicht trifft (ein Fall). Nicht geliefert sind #13 (Ausnahmen), #17 (JSON/JUnit), #18
   (Regel-ID je Kante) und #19 Teil 2 („ruft auf“, inferierte Typen; bleibt beim Review). `architecture-check` braucht
   sie nicht, das Lastenheft verlangt sie nicht ([ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) Nr. 3 f) und
   §Konsequenzen). **Keine Ausnahme** bleibt: [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) Nr. 3 f) gilt
   unverändert. Der Trigger ist je Issue die Lieferung (Release-Notes beim Wechsel des Pins).
5. **Keine Ausnahme: der Aufruf prüft vier Schlüssel.** Das Aufrufskript von `architecture-check` weist wie `allow` auf
   oberster Ebene und `markers.ignore_symbols` auch `ignore_configurations` und `acknowledge` ab (Exit 2 vor dem Start
   von a-check, jede Quotung). Das ist [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) Nr. 3 f) mit zwei
   Schlüsseln mehr, keine Lockerung. Fundort und Wirkung:
   - `ignore_configurations` steht unter `build_edges` und nimmt Gradle-Konfigurationen aus der Prüfung: Eine Kante aus
     `testImplementation` ist ohne den Schlüssel ein `wrong-direction` und mit ihm kein Befund
     (`schluessel-ignore-ohne`, `schluessel-ignore-mit`); auf oberster Ebene meldet a-check selbst Exit 2, das Feld sei
     unbekannt (`schluessel-ignore-oben`). Ohne `build_edges` ist er wirkungslos; die Prüfung sperrt ihn vor, damit eine
     Übernahme von `build_edges` (Nr. 3 a)) über ihn entscheidet.
   - `acknowledge` steht an einer Schicht mit der Rolle `port`, Form `{port-scope: <Begründung>}`, und quittiert die
     Port-Scope-Meldung („Port-Glob(s) erreichen den App-Baum nicht — port-locality bleibt dafür ungeprüft“); an einer
     Schicht mit der Rolle `app` und auf oberster Ebene ist es Exit 2 (`schluessel-ack-app`, `schluessel-ack-oben`),
     an einer Port-Schicht angenommen (`schluessel-ack-port`). Den Anlass der Meldung erzeugt dieser Baum nicht; die
     Wirkung folgt dem Meldungstext von a-check, Fundort und Form sind geprobt. Der Schlüssel nimmt einen Hinweis,
     der eine ungeprüfte Regel nennt, aus der Ausgabe.
   - Die Prüfung des Aufrufs sucht den Schlüssel in den Zeilen ohne Kommentar und hängt nicht an der Verschachtelung
     (wie bei `ignore_symbols`). Die Schlüsselprobe im Lauf der Beispiele hängt darum die Form an, in der a-check den
     Schlüssel annimmt: `build_edges: {dialect: gradle-kotlin, files: ["**/build.gradle.kts"], ignore_configurations:
     ["test*"]}` und `acknowledge: {port-scope: …}` in der Zeile der Schicht `kern-port`. Eine Form auf oberster
     Ebene wäre für a-check selbst Exit 2 und sagte nichts darüber, ob die Prüfung des Aufrufs den Schlüssel an seinem
     Fundort findet. Die Probe verlangt die Meldung des Aufrufs (`architecture-check: `) und keine Ausgabe von a-check.
6. **Beispiele.** Ein Lauf, [ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 1 als Regel;
   diese ADR bestimmt den Geltungsbereich für die Schalter von a-check selbst, die Aufzählung in
   [ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) bleibt unberührt: Auch `allowed_imports`,
   `implements` und `forbidden_constructs` sind verbietende Zeilen; wer eine solche Zeile hinzufügt oder in dem ändert,
   was sie trifft, bringt im selben Slice das Beispiel nach
   [ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 1 mit (Nr. 3 d) und Nr. 8 für die zwei
   letzten). Dass Beispiel 42 `allowed_imports` belegt, folgt aus dieser Bestimmung, nicht aus
   [ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md).
   - **17** (ausgeschriebener `java.sql.Connection` ohne Import im Kern): Der `construct-leak` an
     `B17JdbcOhneImport.kt:3` bleibt; dazu kommt an derselben Zeile ein `app-impurity` (`beispiele-neu`), das
     `qualified_names` belegt. `erwartet.txt` bekommt eine Zeile.
   - **18** (je Typmodul ein ausgeschriebener Name): unverändert, `construct-leak` in drei Dateien.
   - **42** (neu): ein Typmodul importiert einen JDK-Typ außerhalb der geschlossenen Liste, der nicht auf der Sperrliste
     steht (`java.util.concurrent.atomic.AtomicLong`); der Befund ist allein `import-unlisted` (`typmodul-neu`,
     `Unlisted.kt`; `beispiele-neu`, `B42Import.kt`). Es belegt die Zeile `allowed_imports`: Beispiel 18 trifft Namen
     ohne Import, nicht sie.
   - **43** (neu): eine Quelldatei in einem Verzeichnis ohne Schicht-Glob; der Befund ist `layer-unassigned` an Zeile 1
     (`beispiele-neu`, `B43OhneSchicht.kt`). Es belegt die Zeile `coverage: fail`, die keine verbietende Zeile im Sinn
     von [ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 1 ist; ohne das Beispiel hielte
     kein Lauf, dass der Schalter anschlägt.
   - `qualified_names` bekommt kein eigenes Beispiel: Es trägt die zweite Zeile von Beispiel 17. Die Java-Hälfte der
     vier Einträge für die JDK-Technik bekommt kein eigenes Beispiel, obwohl Java-Dateien im Scan liegen: Beispiel 17
     trifft dieselbe Zeile und wird rot, wenn der Eintrag für `java.sql` entfällt; Java ist eine Variante
     ([ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 1).
   - Die Nummern sind die nächsten freien am Stand dieser ADR; sind sie bei der Umsetzung vergeben, gelten die dann
     nächsten. Die Zahl der Beispiele hält `beispiele_soll` im Skript
     ([ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 2).
7. **Ausgang für `THR-031`**, getrennt nach den zwei Teilen der Bedrohung
   ([`SPEC-039`](../../../spec/specification.md#spec-039--threat-record)). Der Eintrag in
   [`SPEC-113`](../../../spec/specification.md#spec-113--stride-risikoregister) bleibt (Hoch, `OPEN`), bis `SEC-26`
   `PASS` hat; die Form ändert sich, `residualRisk` nicht.
   - a) **Abhängigkeit auf ein Adaptermodul und Zugriff auf Datei, Netz, Datenbank, Reflection: gemindert mit Grenze.**
     Die Eigenschaft ist das Negative-Kriterium „Logik im Typmodul“ von
     [`LH-FA-01`](../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) (die Architekturprüfung
     schlägt fehl). Die Abhängigkeit bleibt voll geprüft (Allowlist der Build-Datei, Kanten der Schicht). Der Zugriff
     ist für **Importe** eine geschlossene Liste (Nr. 2 b)), für **ausgeschriebene Namen** weiter die Sperrliste, jetzt
     mit `qualified_names` über `tech` für die Technik; ein Name in einer Zeichenkette bleibt ein Befund
     (`zeichenkette-neu`). Die Fitness Function ist
     Beispiel 18 (läuft) und Beispiel 42 (läuft mit der Umsetzung; bis dahin belegt `typmodul-neu` den Befund). Es
     bleiben unentdeckt: ein ausgeschriebener Name eines JDK-Typs, den weder die Sperrliste noch `tech` nennt, ein Name
     aus `java.lang` außer den gesperrten, ein gesperrter Name als bloßer Typ ohne Aufruf, ein umbrochener Name, ein
     inferierter Typ und ein zur Laufzeit zusammengesetzter Name. Warum die Grenze tragbar ist, steht wie in
     [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) §Konsequenzen: Ein Typmodul ist eine Datenklasse, eine
     Änderung daran im Diff klein und sichtbar, die Kanten sind voll geprüft, und der Import — die Form, die ein Agent
     natürlich schreibt — ist geschlossen.
   - b) **Logik im Typmodul** (Methoden mit Rumpf, `init`-Blöcke, Getter mit Rumpf,
     [`SPEC-253`](../../../spec/specification.md#spec-253--typdeklaration-und-registrierung) Nr. 1 b)):
     `architecture-check` meldet sie nicht. Sie hält der Test in `make test`, den ein eigener Slice trägt
     ([ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 3 a)): Mit dem Test auf dem
     Hauptzweig ist der Teil **gemindert**, davor ist er **offen** und bis dahin zugleich **akzeptiert**, und das Review
     hält ihn. Trigger in beiden Fällen: ein Typmodul trägt Logik, die Test oder Review nicht fand (ein Fall).
   - c) **Rest.** Nach bestandenem `SEC-26` setzt der Security Owner `residualRisk` nach SPEC-039 fest; einen Rest, der
     danach hoch bleibt, nimmt er in einem eigenen `RiskAcceptance`-Record nach
     [`SPEC-056`](../../../spec/specification.md#spec-056--risikoakzeptanz-und-ausnahmeregel) an, befristet nach
     [`SPEC-202`](../../../spec/specification.md#spec-202--rollen-und-freigaben) Nr. 4. Die Annahme dieser ADR ist keine
     Risikoakzeptanz; die Freigabeschwelle nach SPEC-202 Nr. 5 bleibt.
8. **`ProcessStepPort` ([ADR-0021](0021-workflow-engine.md)).** Der Trigger „a-check drückt das Importverbot für
   `ProcessStepPort` aus“ aus [ADR-0021](0021-workflow-engine.md) §Re-Evaluierungs-Trigger ist mit v0.25.0 eingetreten:
   `forbidden_constructs` je Schicht trifft ein Driving-Adapter-Modul (`processstepport-forbidden`).
   [ADR-0021](0021-workflow-engine.md) führt den eingetretenen Trigger und den Ausgang in ihrer Geschichte; die Regel
   entsteht nicht mit dieser ADR und hängt nicht an ihr, sondern kommt mit dem Slice, der sie baut, **samt Beispiel**
   ([ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 1, `ARCH-NEG-20`); bis dahin trägt
   [ADR-0021](0021-workflow-engine.md) die Hinnahme („Negativ, akzeptiert“), und das Review hält die Regel. Zwei
   Hinweise für den Slice: `forbidden_constructs` (in Gebrauch für die Driven Ports in den sieben Paketen
   `adapter.driving` mit Workern) nimmt Dateien unter `composition_root` aus, und das Beispiel von
   `ARCH-NEG-20` ist der REST-Driving-Adapter einer Komposition; `constructs` mit Zone und `composition_root: forbid`
   trifft beide (`processstepport-constructs`).

## Verglichene Alternativen

**Umfang der Übernahme.**

| Option | Pro | Contra |
|---|---|---|
| A — Nichts übernehmen, Pin bleibt, `.a-check.yml` unverändert | Kein Aufwand; die Konfiguration läuft unverändert | Der Trigger bliebe unbeantwortet; Name ohne Import hinter erlaubter Kante, Kotlin-Standardimporte außerhalb der Sperrliste und die Quelldatei ohne Schicht (nur ein Hinweis) blieben akzeptierte Negative, obwohl a-check sie heben kann |
| **B — Gezielt: `qualified_names`, `allowed_imports`, `coverage` (gewählt)** | Drei Schalter, null Befunde auf dem Baum, drei Negative gehoben; keine zweite Regelquelle, keine Lockerung | Zwei Beispiele kommen dazu, eines bekommt eine zweite Zeile; zwei Schlüssel mehr in der Prüfung des Aufrufs; zwei Befundzeilen je Name der JDK-Technik |
| C — Alles einschalten (`build_edges`, `cycles`, `strict`, `implements` dazu) | Schärfste Prüfung; Kanten mit Zeile; Modul ohne Quelltext ein Befund | Doppelbefunde, `modules:`-Einträge, Schichten für die BOMs; `cycles` und `strict` heute nicht tragbar; `implements` ohne Fall; längere Laufzeit |
| D — `build_edges` statt der Allowlisten | Eine Pflegestelle für Kanten, Befund je Kante | Ersetzt nur 77 % der verbotenen Paare; Plugin-Pin, Katalog-Alias und Sollform fehlen; B14 fällt heraus |

**Zeichenketten (Nr. 3 f)).**

| Option | Pro | Contra |
|---|---|---|
| **A — Schalter nicht weiter setzen; eine Zeichenkette umschreiben, wenn ein Fehlbefund blockiert (gewählt)** | Kein Befund geht verloren; Reflexion über einen Namen im Text bleibt sichtbar; der Bestand braucht nichts anderes (`repo-neu`) | Ein Fehlbefund blockiert ohne Ausnahmeweg, bis Code oder Regel ändern (Trigger von [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md)) |
| B — `strings: ignore` an jedem Eintrag, der kein Literal sucht | Kein Fehlbefund in Kotlin; Vorlagen-Ausdrücke bleiben Code | Lockerung ohne Anlass: `Class.forName("java.sql.DriverManager")` im Kern und `loadClass("java.net.Socket")` im Typmodul entgehen (`zeichenkette-schalter`); Klassen des JDK hält keine Allowlist einer Build-Datei; in Java wirkt der Schalter nicht |
| C — Ausnahme: `exclude` oder Zone für die Datei | Löst den Einzelfall | Eine Ausnahme nach [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) Nr. 3 f) |

**Namen ohne Import (Nr. 2 a)).**

| Option | Pro | Contra |
|---|---|---|
| A — `qualified_names` nicht einschalten, die vier Einträge behalten | Kein Wechsel; Beispiel 17 unverändert | Name hinter erlaubter Kante und jede andere Technik aus `tech` bleiben ohne Befund |
| B — `qualified_names`, die vier Einträge für die JDK-Technik entfallen | Eine Quelle (`tech`) für Import und Name; vier Zeilen weniger | Lockerung: Die Java-Hälfte entfällt (`java-ohne-eintraege`: `J.java` ohne Befund), ebenso der Name in einem Vorlagen-Ausdruck in Kotlin; `AGENTS.md` §3.6 verlangte eine Begründung für etwas, das nicht sein muss |
| **C — `qualified_names`, die vier Einträge bleiben unverändert (gewählt)** | Nichts wird weicher (`java-doppelt` meldet jeden Befund von `java-alt` weiter); keine Änderung an den vier Zeilen; Name hinter erlaubter Kante und andere Technik gehoben | Zwei Befundzeilen je Name der JDK-Technik in Kotlin (`app-impurity` und `construct-leak`), zwei Pflegestellen für dasselbe Muster (`tech` und `constructs`, wie heute); der Befund `app-impurity` gilt für Kotlin allein |
| D — `qualified_names`, die vier Einträge mit der Zone `/src/main/kotlin/` | Kein Doppelbefund: für Kotlin gilt allein `qualified_names`, für Java der Eintrag (`java-zone`) | Der Name in einem Vorlagen-Ausdruck in Kotlin entgeht (`java-zone`, `K.kt` Zeile 4): Lockerung; die Zone koppelt die Regel an die Verzeichnisform der Quellen |

**Typmodule (Nr. 2 b)).**

| Option | Pro | Contra |
|---|---|---|
| A — Sperrliste unverändert | Kein Wechsel | Ein JDK-Typ als Import außerhalb der Sperrliste und Kotlin-Standardimporte bleiben unentdeckt; Trigger #16 von [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) bliebe unbeantwortet |
| **B — `allowed_imports` für Importe, Sperrliste in `constructs` für Namen (gewählt)** | Der Import — die Form, die ein Agent schreibt — ist geschlossen und folgt `SPEC-076` d) wörtlich; Schichtbindung ohne Zone | Zwei Befunde für einen gesperrten Import; die Zone der Sperrliste bleibt ein Teilstring des Pfads |
| C — Die Pakete der Sperrliste als `forbidden_constructs` der Schicht statt als `constructs` | Keine Zone, die ein Pfad stillschalten kann; kein Nachzug je neuer Schicht | Teilstring ohne Wortgrenze: `sun.` träfe auch einen Namen, der so endet; die Namen aus `java.lang` brauchen weiter `constructs` |
| D — Sperrliste streichen, `allowed_imports` allein | Eine Regel statt zwei | Ein ausgeschriebener Name ohne `tech`-Muster (`java.io.File`) und die Namen aus `java.lang` blieben unentdeckt (`typmodul-neu`, `Fqn.kt`) |

**Inhalt der Liste (Nr. 2 b)).**

| Option | Pro | Contra |
|---|---|---|
| A — Nur die vier JDK-Typen | Kürzeste Liste | Ein Typmodul in Java kann `List<String>` nicht deklarieren (`java.util.List` ist `import-unlisted`) |
| **B — Die Typen von SPEC-254, die ein Import voraussetzt, mit `java.util.List`, dazu die Pakete von `blf-api` und der Typmodule; keine Standardbibliothek (gewählt)** | Jeder Eintrag gehört zu einem Typ der Tabelle, zu `blf-api` oder zu den Typmodulen, jeder andere ist als Änderung der Regel erkennbar; Kotlin und Java tragen alle Typen von SPEC-254 und die Annotationen (`typmodul-liste`) | Ein ausdrücklicher Import aus der Standardbibliothek ist rot, die Abhilfe ist, ihn zu streichen |
| B ohne die beiden Pakete | Allein Typen der Tabelle | Ein Typmodul in Java mit einer Annotation oder einem Kotlin-`enum` aus einem Unterpaket ist rot, ohne dass eine Regel verletzt ist (`typmodul-liste-ohne-api`); [`LH-FA-01`](../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) sagt Java-Typen über Annotationen zu |
| C — B und die Kotlin-Standardbibliothek als Präfix (`kotlin.`) | Kein Streichen nötig | `kotlin.io`, `kotlin.reflect` und `kotlin.concurrent` kämen mit; die Liste nennt Pakete, die kein Typ von SPEC-254 braucht |

**Abdeckung (Nr. 2 c)).**

| Option | Pro | Contra |
|---|---|---|
| A — `coverage: fail` nicht einschalten, der Hinweis in `a-check.err` bleibt | Kein Schalter | Ein stiller Ausfall bei Exit 0, den `make gates` nicht zum Fehler macht (`ohne-schicht-ohne-schalter`) |
| **B — `coverage: fail` ohne `build_edges` (gewählt)** | Eine Zeile; Baum und Beispiele ohne Befund; kein Doppelbefund, keine Pflege unter `modules:`, keine Schicht für die BOMs | Sieht kein Modul ohne Quelltext; ein Beispiel dazu (43) |
| C — `coverage: fail` mit `build_edges` | Sieht auch Module ohne Quelltext | Pflege und Doppelbefunde von `build_edges` (Nr. 3 a)); beide BOMs brauchen eine Schicht |
| D — Das Aufrufskript wertet den Hinweis aus `a-check.err` als Fehler | Keine Konfiguration | Eigener Prüfcode für eine Regel, den [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) Nr. 1 ausschließt; der Text des Hinweises ist kein Vertrag von a-check |

## Umfang der Ablösung

„Abgelöst“ heißt: die Stelle gilt nicht mehr, an ihre Stelle tritt die genannte Nummer dieser ADR. „Geschärft“: die
Stelle gilt mit dem Zusatz. „Beantwortet“: ein Trigger, der eingetreten ist. Alles, was nicht genannt ist, gilt
unverändert, darunter Nr. 1, 2, 3 a) bis b), d) und e), Nr. 5, die Option D, die Fitness Function der Allowlists und
der Sollform, die Re-Evaluierungs-Trigger der Dauer, der Ausnahme und der Lastenheft-Lesart; die vier Einträge unter
`constructs` für die JDK-Technik ([ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) Nr. 3 c)) bleiben.

[ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) (Accepted):

| Stelle | Ausgang |
|---|---|
| Nr. 3 c), „die **Sperrliste der Typmodule** nach Nr. 7: Muster auf Pakete und Namen, die ein Typmodul nicht nutzen darf,“ | geschärft durch Nr. 2 b): Importe über `allowed_imports`; die Muster für Pakete und Namen ohne Import bleiben, die Zone und der Nachzug je neuer Schicht auch |
| Nr. 3 f), „Die beiden Schlüssel `allow` (oberste Ebene; `allow` innerhalb von `shapes` ist die Allowlist) und `markers.ignore_symbols` prüft der Aufruf“ | abgelöst durch Nr. 5: vier Schlüssel; Bestimmung von „Ausnahme“ unverändert |
| Nr. 4, Beispiel 17 | geschärft durch Nr. 6: eine zweite Zeile `app-impurity` an derselben Zeile |
| Nr. 4, „Das sind neunzehn Beispiele“ und „Schlüsselprobe“ | abgelöst durch Nr. 6: Beispiele 42 und 43 kommen dazu, die Zahl folgt [ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 2; die Schlüsselprobe deckt vier Schlüssel |
| Nr. 6, zweiter Punkt, „Nicht erfüllt für: … einen Namen ohne Import zu einem Modul hinter einer erlaubten, aber rollenwidrigen Kante“ | abgelöst für Kotlin durch Nr. 2 a), sofern der Name mit dem `package_base` beginnt oder `tech` ihn trifft; die übrigen Formen bleiben nicht erfüllt |
| Nr. 7, „von der geschlossenen Liste zulässiger Typen im Bytecode auf eine **Sperrliste im Quelltext**“ | abgelöst durch Nr. 7: für Importe geschlossen, für ausgeschriebene Namen Sperrliste; der Ausgang ist je Teil bestimmt (Zugriff gemindert mit Grenze, Logik nach Nr. 7 b)) |
| §Konsequenzen, „Negativ (Quelle Spezifikation): Kein Bytecode“, Trigger „a-check-Issue #20 (F4) oder #19 (F10)“ | beantwortet durch Nr. 1: #20 übernommen, #19 Teil 1 nicht übernommen (Nr. 3 d)); der Name hinter erlaubter Kante und Kotlin-Standardimporte sind für Kotlin gehoben (Nr. 2 a), b)) |
| §Konsequenzen, „Negativ (Quelle Spezifikation, Heuristik von `constructs`)“, Trigger „a-check-Issue #23 oder #20“ | beantwortet durch Nr. 3 f): Das Negativ gilt weiter, sein Trigger ist ein Fehlbefund im Bestand |
| §Konsequenzen, „Negativ (Sicherheit, `THR-031`, …)“, Trigger „Issue #16 (F9)“ | beantwortet durch Nr. 2 b) und 7; ein JDK-Typ außerhalb der Sperrliste ist als Import ein Befund |
| §Konsequenzen, „Negativ: Die Ausnahmefreiheit prüft der Aufruf nur an den Schlüsseln `allow` und `markers.ignore_symbols`“ | abgelöst durch Nr. 5 |
| §Konsequenzen, „Negativ (Quelle Spezifikation): Kein Prüfaufbau“, Trigger „Issue #14 (F7)“ | geschärft durch Nr. 2 c): Eine Quelldatei in keiner Schicht ist ein Befund; ein Modul ohne Quelltext und eine fehlende Wurzel bleiben Negative |
| §Konsequenzen, die beiden Negative zu Plugin und Versionskatalog, Trigger „#15 (F5)“ | beantwortet durch Nr. 3 a): Negativ akzeptiert, neuer Trigger dort |
| §Konsequenzen, Folgepflicht (Spezifikation): `SPEC-076` d), `SPEC-253` Nr. 1 a) und b), `SPEC-082`, `SPEC-057` `SEC-26` (a), `SPEC-113` `THR-031` Anm. 2, `SPEC-279` Nr. 3 und 4 | geschärft durch die Folgepflicht Spezifikation dieser ADR |
| §Konsequenzen, Folgepflicht (an a-check, Issues angelegt), nach Priorität | abgelöst durch Nr. 1 und 4: geliefert sind #14, #15, #16 (teils), #19 Teil 1, #20 bis #24; offen #13, #17, #18, #19 Teil 2 |
| §Fitness Function, Zeile „Aufruf von a-check“ und Zeile „Negative Beispiele, ein Lauf“ | geschärft durch die Fitness Function dieser ADR (vier Schlüssel, Beispiele 42 und 43) |
| §Re-Evaluierungs-Trigger, erster Punkt (Issues #13 bis #20 und #23) | beantwortet und abgelöst durch Nr. 1; an seine Stelle treten die Trigger dieser ADR |
| §Re-Evaluierungs-Trigger, dritter Punkt, „Modul ohne Schicht“ | geschärft durch Nr. 2 c): gilt für ein Modul ohne Quelltext und eine fehlende Wurzel; eine Quelldatei in keiner Schicht ist ein Befund |
| §Re-Evaluierungs-Trigger, vierter Punkt, „(Messgröße: eine Änderung an `SPEC-113` oder `SPEC-057`)“ | geschärft: Die Messgröße ist eine Änderung der Einstufung von `THR-031` oder der Form von `SEC-26` (a), die die Sperrliste und die Liste nicht kennen; der Nachzug aus dieser ADR (Folgepflicht Spezifikation und Security Owner) ist keine solche Änderung, sondern die Antwort auf den Trigger |

## Konsequenzen

- Positiv: Drei akzeptierte Negative von [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) sind gehoben oder
  geschärft (Name hinter erlaubter Kante und andere Technik ohne Import, Import eines
  JDK-Typs oder Kotlin-Standardtyps außerhalb der Sperrliste in einem Typmodul, Quelldatei in keiner Schicht), jeweils
  für Kotlin, wo a-check die Form nur dort kennt.
- Negativ, akzeptiert (Zeichenkette, Nr. 3 f)): Ein Fehlertext, der ein gesperrtes Paket nennt, ist weiter ein Befund,
  den nur eine andere Schreibweise behebt. Trigger: ein solcher Fehlbefund im Bestand oder in einem Diff (ein Fall).
- Negativ, akzeptiert (Eigenschaftskette, Nr. 2 a)): Ein gepunkteter Ausdruck, dessen Teil ein `tech`-Muster als
  Teilstring trifft, ist ein Befund „importiert“, ohne Ausnahmeweg. Trigger: ein Fehlbefund dieser Klasse blockiert
  einen Diff (ein Fall); dann prüft die Folge-ADR, die betroffenen Muster an den Anfang des Namens zu binden (`^…\.` mit
  `match: regex`, `eigenschaftskette-eng`).
- Negativ, akzeptiert (Typmodul, Nr. 2 b) und 7): Ein ausgeschriebener Name eines JDK-Typs ohne `tech`-Muster und ohne
  Sperrliste (`java.util.concurrent.Executor`) bleibt unentdeckt, ebenso ein gesperrter Name als bloßer Typ ohne Aufruf.
  Trigger: ein Review findet einen solchen Verstoß in einem Typmodul (ein Fall), oder a-check macht den
  ausgeschriebenen Namen ohne `tech`-Eintrag zur Kante für `allowed_imports` (Release-Notes); dann entfällt die
  Sperrliste für Pakete.
- Negativ, akzeptiert (Liste): Wer einen Typ in die Liste von `allowed_imports` aufnimmt, ändert die Regel; dass der
  Eintrag zu einem Typ von [`SPEC-254`](../../../spec/specification.md#spec-254--datentypen-und-typabbildung), den ein
  Import voraussetzt, zu `blf-api` oder zu den Typmodulen gehört, liest das Review im Diff an `.a-check.yml`. Trigger:
  ein anderer Eintrag ging durch (ein Fall).
- Negativ, akzeptiert (Java-Import): Eine Java-Datei, die eine Kotlin-Klasse einer anderen Schicht importiert, bekommt
  keinen gesicherten Kantenbefund (`java-kante`); die Lücke besteht auch ohne diese ADR. Warum tragbar: Eine verbotene
  Kante zwischen Modulen hält die Allowlist der Build-Datei, und ein Paket der zweiten Rolle trifft das Textmuster auch
  in Java. Nicht gehalten ist eine Klasse hinter einer erlaubten Modulkante, die nur die Rolle verbietet, etwa
  `adapter.driving` der Governance zur Hauptrolle von `open-iam-access` (`java-rolle`); das hält das Review.
  Java-Dateien liegen heute nur in `blf-model`, `blf-engine` und `blf-persistence-postgresql`, keine davon in einem
  Paket der zweiten Rolle. Trigger: ein Review findet eine rollenwidrige Kante aus einer Java-Datei (ein Fall), oder
  a-check löst Importe in Java gegen Kotlin-Ziele auf (Release-Notes beim Wechsel des Pins); dann entfallen auch die
  Einträge für `blf-api` und die Typmodule (Nr. 2 b)).
- **Dauer, eigener eingetretener Trigger von [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md), nicht von
  dieser ADR ausgelöst:** Die Grenze von 3 s ist in jedem der zwölf Läufe schon mit der bestehenden Konfiguration
  überschritten (Median 5,6 s, gemessen unter Fremdlast; ob ein ruhiger Rechner darunter bleibt, ist nicht gemessen).
  Der gescannte Quelltext ist seit dem 2026-12-02 von 0,48 auf 5,9 MB gewachsen, und die Einträge unter `constructs`
  tragen etwa zwei Drittel der Rechenzeit (5,0 s mit, 1,7 s ohne sie; Einzelmessung). Diese ADR kommt mit etwa einem
  Sechstel dazu. Sie ändert die Grenze nicht. **Vorschlag:** eine eigene Folge-ADR zu
  [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md), nach einer Messung auf ruhigem Rechner, die zwischen einer
  schnelleren Mustersuche in a-check (Issue dort) und einer neuen Grenze wählt; bis dahin bleibt der Trigger als
  eingetreten offen.
- Negativ (Logik im Typmodul, Nr. 7 b)): `architecture-check` meldet sie nicht; Träger und Trigger nennt Nr. 7 b).
- Negativ, akzeptiert (Ausnahme): Die Prüfung des Aufrufs nennt vier Schlüssel; ein künftiger Schlüssel von a-check, der
  etwas aus der Prüfung nimmt, fällt erst im Review auf. Trigger: ein Review findet einen solchen Schlüssel in
  `.a-check.yml` (ein Fall).
- Negativ, akzeptiert (nicht übernommen): Nr. 3 nennt je Schalter Grund und Trigger; die Grenze 4 der
  Sensor-Beschreibung (Kanten aus Plugin und Versionskatalog) bleibt, die Grenze 5 (Modul ohne Schicht) verengt sich auf
  Module ohne Quelltext und fehlende Wurzeln (Nr. 2 c)).
- Negativ, akzeptiert (Abdeckung, Nr. 2 c)): Der Schalter sieht kein Modul ohne Quelltext und keine fehlende Wurzel.
  Trigger: ein Befund `layer-unassigned` verlangt einen `exclude` unter einem Modulverzeichnis (ein Fall), oder a-check
  macht ein Modul ohne Quelltext ohne `build_edges` zum Befund (Release-Notes).
- Negativ: Ein gesperrter Import ist zwei Befundzeilen; ein Name der JDK-Technik im Kern zwei (`app-impurity`,
  `construct-leak`), im Typmodul vier (`Fqn.kt`: `app-impurity`, zwei `construct-leak`, `import-unlisted`). Rauschen,
  keine Falschmeldung. Trigger: a-check kennt `qualified_names` für Java und sieht einen Namen in einem
  Vorlagen-Ausdruck (Release-Notes); dann entfallen die vier Einträge für die JDK-Technik.
- Folgepflicht (Spezifikation, vor der Umsetzung): Die Spezifikation folgt der Entscheidung; der Entwurf liegt dieser
  ADR bei und wird mit ihr angenommen —
  - `SPEC-076`: Zeichenketten und Vorlagen, Java-Importe als Grenze der Prüfung, in d) die Pakete von `blf-api` und der
    Typmodule in der Liste;
  - `SPEC-080`: die Schlüssel, bei denen `architecture-check` mit Exit 2 endet, sind vier;
  - `SPEC-082`: ein Beispiel je Form, die eine eigene Zeile hält; Beispiel 42 in der Zeile `ARCH-NEG-12`, der doppelte
    Befund von Beispiel 17, eine Zeile für Beispiel 43, die Schlüsselprobe über vier Schlüssel;
  - `SPEC-279` Nr. 2 (eine Quelldatei in keiner Schicht ist ein Befund) und Nr. 4 (Zeile `HEX-02`: Name ohne Import);
  - `SPEC-253` Nr. 1 a): die Abhängigkeitsregel über Allowlist und Liste der Importe;
  - `SPEC-057` `SEC-26` (a): die Eingabe nennt zusätzlich einen Import außerhalb der Liste, das Orakel verlangt
    je Eingabe einen Befund;
  - `SPEC-113` Anm. 2: Importe über die geschlossene Liste, ausgeschriebene Namen über Sperrliste und Muster der
    Technik, mit der Grenze aus Nr. 7; `residualRisk` setzt der Security Owner (unverändert).
- Folgepflicht (Konfiguration und Skripte, die Umsetzung; sie wird als eigener Slice in `open/` angelegt, sobald diese
  ADR angenommen ist): `.a-check.yml`: der Kopfkommentar nennt diese ADR und vier Schlüssel statt zwei,
  `qualified_names: [kotlin]`, `allowed_imports` für `iam-types`, `coverage: fail`; die Kommentare stimmen mit dem Stand
  überein — „Ausgeschriebene Namen der JDK-Technik aus tech, Zone die Adapter“ (die Einträge halten Java und den Namen
  im Vorlagen-Ausdruck), der Kommentar zur Zone der Sperrliste und zur Kopplung („eine neue Schicht … kommt in die
  Zone“) bleiben; `tools/repo/architecture-check.sh`: Prüfung und Kommentar um `ignore_configurations` und
  `acknowledge`; `tools/repo/architecture-fixtures.sh`: Liste `schluessel` um je eine Schreibweise beider Schlüssel in
  der Form nach Nr. 5, `beispiele_soll` nach [ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md),
  `tools/repo/architecture/beispiele/`: die Dateien von Beispiel 42 (in einem Typmodul) und 43 (unter einem Verzeichnis
  ohne Schicht) und in `erwartet.txt` die zweite Zeile von B17 (`app-impurity`), die von B42 (`import-unlisted`) und die
  von B43 (`layer-unassigned`).
- Folgepflicht (Sensor-Beschreibung und Index): `harness/sensors/architecture-check.md`: §Vertrag (vier Schlüssel),
  Tabelle „Prüfer und Regelquellen“ (Zeilen „JDK-Technik ohne Import“ und „Sperrliste der Typmodule“), §Ein Modul oder
  eine Kante nachtragen (Liste nach Nr. 2 b)), §Beispiele (Zeile 17, Zeile 42 und 43), §Grenze (Nr. 1 bis
  3 und 5 und 6 nach dem Stand dieser ADR; neue Grenzen: ein Name ohne `tech`-Muster, eine Eigenschaftskette als Kante,
  ein Name im Vorlagen-Ausdruck); `harness/README.md` §Sensors: die Zeilen von `architecture-check` und
  `architecture-fixtures` nennen diese ADR und keine feste Zahl; `repo.mk` (Hilfetext) und
  `docs/developer/bauen-und-testen.md`: keine Zahl, soweit kein Lauf sie hält (nach
  [ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md)).
- Folgepflicht (Reviewer-Skill, nach [ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md)): Die
  Zeile „Regel, die kein Gate hält“ nennt `allowed_imports`, `implements` und `forbidden_constructs` unter den
  verbietenden Zeilen und die Logik im Typmodul als Regel, die das Review hält, solange der Test nach Nr. 7 b) nicht auf
  dem Hauptzweig läuft, dazu den rollenwidrigen Import aus einer Java-Datei; ein Eintrag in `allowed_imports`, der weder
  zu einem Typ von SPEC-254 noch zu `blf-api` noch zu den Typmodulen gehört, ist ein Diff an der Regel (HIGH).
- Folgepflicht (Security Owner, nach der Umsetzung): `residualRisk` und `status` von `THR-031` nach SPEC-039 neu
  bewerten; die Freigabeschwelle nach SPEC-202 Nr. 5 bleibt wie in
  [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md).
- Folgepflicht (bei Annahme): Der ADR-Index vermerkt bei [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md)
  „teils abgelöst“ auch durch diese ADR.
- Die Stempel unter `stempel/` ändern sich mit `.a-check.yml` von selbst (Eingang nach
  [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md)); sie schreibt allein der Lauf ihrer Einheit.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| a-check über den Arbeitsbaum | Grün auf dem Baum mit `qualified_names`, `allowed_imports` und `coverage: fail` | `make architecture-check` |
| Aufruf von a-check | `ignore_configurations` oder `acknowledge` in `.a-check.yml` ergibt Exit 2 vor dem Start von a-check, wie `allow` und `markers.ignore_symbols`; die Probe hängt die Form an, die a-check annimmt (Nr. 5). Rot macht sie etwa: ein Schlüssel aus der Prüfung entfernt | `make architecture-check`, `make architecture-fixtures` |
| Beispiel 17 | Der Befund an `B17JdbcOhneImport.kt:3` ist `construct-leak` und `app-impurity`. Rot macht ihn etwa: `qualified_names` entfernt (die zweite Zeile fehlt), die Zeile `java.sql` aus `tech` entfernt, der Eintrag `java.sql` aus `constructs` entfernt (die erste fehlt) | `make architecture-fixtures` |
| Beispiel 42 | Ein Import außerhalb der Liste in einem Typmodul ist `import-unlisted`. Rot macht ihn etwa: `java.util.concurrent.atomic.AtomicLong` in die Liste aufgenommen, `allowed_imports` entfernt, die Schicht `iam-types` in der Liste vertippt (Exit 2 von a-check) | `make architecture-fixtures` |
| Beispiel 43 | Eine Quelldatei in keiner Schicht ist `layer-unassigned`. Rot macht ihn etwa: `coverage: fail` entfernt (dann nur ein Hinweis), ein Schicht-Glob, der das Verzeichnis des Beispiels trifft | `make architecture-fixtures` |
| Beispiel 18 | Je Typmodul ein Befund `construct-leak`. Rot macht ihn etwa: das Muster `java.io` aus der Sperrliste entfernt | `make architecture-fixtures` |

Die Java-Hälfte der vier Einträge für die JDK-Technik hat keine eigene Fitness Function: Beleg ist die Probe
`java-doppelt`, dieselbe Zeile hält Beispiel 17. Die Logik im Typmodul trägt der Test nach Nr. 7 b), nicht diese ADR.
Review ist keine Fitness Function
([ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 3).

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- a-check eines der Issues #13, #17 oder #18 oder #19 Teil 2 liefert (Messgröße: Release-Notes beim Wechsel des Pins);
  dann prüft diese ADR, ob die zugehörige Form zurückkehrt;
- ein Import in ein Paket der zweiten Rolle ohne Befund bleibt (Nr. 4 zu #24; ein Fall);
- ein Fall nach Nr. 3 eintritt: eine Kante, die die Allowlist nicht ausdrückt, a-check beurteilt Kanten innerhalb einer
  Schicht (`build_edges`); ein Zyklus zwischen Schichten über erlaubte Kanten bleibt ungemeldet (`cycles`); eine Probe
  mit `strict: true` meldet auf dem Baum keinen `root-unmatched`; eine Klasse außerhalb des Hexagons implementiert eine
  Schnittstelle des Hexagons ohne Befund (`implements`); ein Fehlbefund in einer Zeichenkette (`strings:
  ignore`) — je ein Fall bzw. eine Probe;
- ein Review einen Verstoß findet, den eine Grenze nach Nr. 2 oder 7 durchließ: einen ausgeschriebenen Namen in einem
  Typmodul ohne `tech`-Muster und ohne Sperrliste, einen Eintrag in `allowed_imports`, der weder zu einem Typ von
  SPEC-254 noch zu `blf-api` noch zu den Typmodulen gehört, einen neuen Schlüssel von a-check, der etwas aus der Prüfung
  nimmt, Logik in einem Typmodul (je ein Fall);
- ein Fehlbefund aus einer Eigenschaftskette einen Diff blockiert (Messgröße: ein Fall); ein Befund `layer-unassigned`
  einen `exclude` unter einem Modulverzeichnis verlangt (ein Fall);
- a-check `qualified_names` für Java kennt und einen Namen in einem Vorlagen-Ausdruck sieht, a-check ein Modul ohne
  Quelltext ohne `build_edges` zum Befund macht oder den ausgeschriebenen Namen ohne `tech`-Eintrag für
  `allowed_imports` zur Kante macht (Messgröße: Release-Notes); dann entfallen die vier Einträge für die JDK-Technik,
  die Grenze der Abdeckung bzw. die Pakete der Sperrliste;
- ein Review eine rollenwidrige Kante aus einer Java-Datei findet (ein Fall) oder a-check Importe in Java gegen
  Kotlin-Ziele auflöst (Messgröße: Release-Notes).

Die Trigger von [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) zur Dauer (3 s), zu Ausnahmen, zur
Einstufung von `THR-031` (geschärft, §Umfang der Ablösung) und zu einer strengeren Lesart des Lastenhefts gelten
unverändert.

## Belege

[`belege/0074/`](belege/0074/README.md) (Proben dieser ADR, `lauf.sh` und je Probe `.out`, `.err`, `.exit`) und
[`belege/0014/a-check-issues/probe-0.25/`](belege/0014/a-check-issues/probe-0.25/README.md) (die Probe zu v0.25.0 je
Entwurf und am Baum). Image von a-check in `belege/0074/`:
`ghcr.io/pt9912/a-check@sha256:dee4e097e106c1c2d2ab909ee8cec41e285b86a9a9ac19354d03b90b2cfa81db` (v0.26.0).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-02 | Proposed. Anlass: der erste Re-Evaluierungs-Trigger von [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) ist mit a-check v0.25.0 eingetreten. Architect-Lauf auf w1 | [`belege/0074/`](belege/0074/README.md) |
| 2026-12-02 | Nachzug nach Review, weiter Proposed: die vier Einträge für die JDK-Technik bleiben (Java, Name im Vorlagen-Ausdruck); `coverage: fail` übernommen; die Liste von `allowed_imports` bestimmt; Ausgang von `THR-031` je Teil; Eigenschaftskette als akzeptierte Grenze; Grund von `cycles` und `implements`; Fundort der zwei Schlüssel; Folgepflichten | Review-Report [`2026-12-02-adr-0074.md`](../../reviews/2026-12-02-adr-0074.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
| 2026-12-02 | Pin auf v0.26.0 nach Entscheidung des Operators; Probe auf dem Baum: 0 Befunde, 19 Beispiele wie erwartet, Schlüsselprobe Exit 2 | CHANGELOG von a-check §0.26.0 |
| 2026-12-22 | Nachzug am heutigen Baum, weiter Proposed: Belege mit v0.26.0 neu gefahren; #22 und #24 beantwortet; Schalter für Zeichenketten nicht am Eintrag zu `ARCH-NEG-43`; Paket von `blf-api` in der Liste statt Negativ für Java-Typmodule; Java-Importe als Grenze; Beispiele 42 und 43; Dauer | Review-Report [`2026-12-22-adr-0074-aktualitaet.md`](../../reviews/2026-12-22-adr-0074-aktualitaet.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
| 2026-12-22 | Nachzug nach Review, weiter Proposed: `strings: ignore` nicht weiter übernommen, weil der Bestand keinen Fehlbefund hat und der Schalter Befunde nähme (Nr. 3 f)); Grenze beim Java-Import hinter einer erlaubten Modulkante; Pakete der Typmodule in der Liste; Logik im Typmodul unabhängig von der Reihenfolge (Nr. 7 b)) | Review-Report [`2026-12-22-adr-0074-spec-review.md`](../../reviews/2026-12-22-adr-0074-spec-review.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
| 2026-12-22 | Accepted durch den Operator nach gemeinsamer Prüfung von ADR und Spezifikation | `2026-12-22-adr-0074-spec-review.md` |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
