# ADR-0069: a-check allein als Prüfer von `architecture-check`

**Status:** Proposed

**Datum:** 2026-12-01

**Autor:** Claude Code (Architect) — geschrieben von einem Architect-Lauf auf der Maschine w1. Der Nachzug „Kanten in
ein Typmodul“ (Befund V-2) von [ADR-0068](0068-rollen-der-schichten-und-regel-id-im-architecture-check.md) entstand
ebenfalls auf w1, in einem getrennten Kontext.

**Supersedes:** [ADR-0014](0014-solid-und-architecture-fitness-functions.md) in allen Teilentscheidungen zu
`make architecture-check` außer der Wahl von a-check und der Abbildung seines Exit-Verhaltens auf
[`SPEC-121`](../../../spec/specification.md#spec-121--geschlossene-mengen-und-ergebnisstatus) Nr. 4: die Punkte
„Gradle-Projektgraph“ und „ArchUnit“ in §Entscheidung; der Absatz zum Überführungsschritt (Berichtsform, Modul aus der
Konfiguration, Regel-ID `HEX-01` bis `HEX-06` statt des Regelnamens, Befund ohne Zuordnung als Werkzeugfehler,
Befunde aus Gradle und ArchUnit im selben Bericht); für `architecture-check` der Satz „Ausnahmen laufen über den
Ausnahmevertrag“ (der Halbsatz „eine Unterdrückung allein in der a-check-Konfiguration ist keine Ausnahme“ gilt
weiter); die Wahl von ArchUnit; die Zeilen „Gradle“, „ArchUnit“, „Überführung der Befunde“ und für
`architecture-check` „Negativfixtures“ der Fitness Function; die Aussagen in §Konsequenzen zu Überführung, Gradle,
ArchUnit und doppelten Schichtregeln. In [ADR-0001](0001-hexagonale-kotlin-module.md) allein die Werkzeugnennungen
„Bytecode-Regeln“ und „Gradle-Projektgraph“ der Fitness Function; deren Regeln gelten. Alles Übrige beider ADRs gilt
unverändert, darunter `make solid-check`, `make contract-test` und der ABI-Diff.

**Bezug:**
[`LH-QA-04`](../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
[`LH-QA-15`](../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
[`LH-QA-19`](../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung),
[`LH-FA-20`](../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln),
[ADR-0014](0014-solid-und-architecture-fitness-functions.md), [ADR-0001](0001-hexagonale-kotlin-module.md),
[ADR-0068](0068-rollen-der-schichten-und-regel-id-im-architecture-check.md),
[ADR-0067](0067-port-module-und-domain-modelle.md), [ADR-0063](0063-gepinnte-werkzeuge-und-testumgebungen.md)

**Schärft:** [`SPEC-022`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge),
[`SPEC-075`](../../../spec/specification.md#spec-075--architecture-rule-record),
[`SPEC-076`](../../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check),
[`SPEC-080`](../../../spec/specification.md#spec-080--architektur-ausnahmevertrag),
[`SPEC-081`](../../../spec/specification.md#spec-081--ci-gates-und-reports),
[`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures),
[`SPEC-111`](../../../spec/specification.md#spec-111--solid-regelmatrix),
[`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis),
[`ARC-035`](../../../spec/architecture.md#1-komponenten-übersicht)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR).

---

## Kontext

[ADR-0014](0014-solid-und-architecture-fitness-functions.md) verteilt `make architecture-check` auf a-check (Importe),
den ausgewerteten Gradle-Projektgraph (Kanten, Zyklen) und ArchUnit (Bytecode), verbunden durch einen
Überführungsschritt in JSON und JUnit XML mit Regel-IDs `HEX-01` bis `HEX-06`;
[ADR-0068](0068-rollen-der-schichten-und-regel-id-im-architecture-check.md) (Proposed) zieht Rollen der Schichten und
die Ableitung der Regel-ID am Pin `v0.24.0` nach. Gebaut ist das als Gradle-Task mit rund 1 000 Zeilen Kotlin in
`build-logic`, fünf Regeldateien unter `tools/repo/architecture/` und 48 Fixtures, die großenteils diesen Task prüfen:
Überführung, Bytecode, Regel-ID, Ausnahmen, Modulgraph.

Gemessen: a-check über den ganzen Baum 0,2 bis 0,4 s; `make architecture-check` warm ≈ 10 bis 11 s, fast alles im
Gradle-Task, der für den Bytecode übersetzt; `make architecture-fixtures` 614 bis 644 s für 41 bis 48 Fixtures, je
Fixture ≈ 40 s Wandzeit, davon ≈ 25,6 s ein frischer Gradle-Lauf (≈ 16 s Übersetzen von `build-logic`), 0,37 s
a-check. Die Abdeckungstabelle ([`belege/0014/a-check-abdeckung/`](belege/0014/a-check-abdeckung/README.md)) zählt 20
Prüfungen des Gradle-Teils: 3 deckt a-check `v0.24.0` voll, 8 teilweise, 9 nicht; die fehlenden Funktionen stehen dort
als F1 bis F11.

Vorgaben des Operators: Ziel ist, mit a-check auszukommen; fehlt a-check eine Funktion, geht ein Issue an das Projekt
von a-check. „Es geht nicht um ein 100 % sicheres Gate. Ziel ist, ein Framework zu erstellen, und nicht 80 % der Zeit
mit Gates zu verbringen.“ Die Fixtures waren für den Gradle-Teil da und entfallen mit ihm. Die Spezifikation folgt der
Entscheidung, nicht umgekehrt. Prüfeinheiten bekommen eingecheckte, feingranulare Stempel; die Form beschreibt der
Entwurf 0070 „Eingecheckte Stempel je Prüfeinheit“ (Proposed, auf einem anderen Zweig), ohne regelmäßigen Volllauf.

Was das **Lastenheft** verlangt — eine ADR vereinfacht es nicht; es ist Draft, und eine Änderung daran ist eine
eigene, reviewte Änderung, kein Nebenprodukt eines Slice:

- [`LH-QA-04`](../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung):
  Abhängigkeitsprüfung des Build-Systems, automatisierte Import- und Architekturtests; eine bewusst eingeführte
  verbotene Abhängigkeit lässt den Check fehlschlagen.
- [`LH-QA-15`](../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene): keine Modulzyklen, Kern
  ohne IAM, Frameworks und Adapter; Abhängigkeitsgraph des Builds, Architekturregel-Tests, Fail-Fixtures mit verbotener
  Abhängigkeit.
- [`LH-QA-19`](../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung):
  verbotene Abhängigkeiten und Zyklen blockieren Pull Requests; technische Ausnahmen tragen Regel-ID, Owner,
  Begründung, Scope und Ablaufdatum; eine abgelaufene führt zum Gate-Fehler; Negativfixtures.
- [`LH-FA-20`](../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln): ein Kernmodul, das
  Spring, Micronaut, Kafka, NATS oder JPA importiert, lässt das Architektur-Gate mit identifizierbarer Regelverletzung
  fehlschlagen; die befristete Ausnahme im Boundary-Fall betrifft den Komplexitätsschwellwert, also `solid-check`.

JSON, JUnit XML, Regel-IDs der Form `HEX-nn`, Genehmiger einer Ausnahme, eine Prüfung im Bytecode und Fixtures je
Variante verlangt das Lastenheft nicht; sie stammen aus der **Spezifikation**
([`SPEC-075`](../../../spec/specification.md#spec-075--architecture-rule-record),
[`SPEC-076`](../../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check),
[`SPEC-080`](../../../spec/specification.md#spec-080--architektur-ausnahmevertrag),
[`SPEC-081`](../../../spec/specification.md#spec-081--ci-gates-und-reports),
[`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures),
[`SPEC-111`](../../../spec/specification.md#spec-111--solid-regelmatrix),
[`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis)), die fortschreibbar ist.

## Entscheidung

Wir wählen **a-check allein als Prüfer von `make architecture-check`, ohne Gradle, ohne Bytecode, ohne
Überführungsschritt und ohne Ausnahmen, dazu einen kleinen Satz negativer Beispiele in einem einzigen a-check-Lauf
unter einem Stempel** (Option D). Grund ist die Vorgabe „Framework vor Gates“: Die wesentlichen Hexagon-Regeln —
Richtung der Importe, keine Technik im Hexagon, verbotene Projektkanten, keine Zyklen, Ports in den Port-Modulen —
hält a-check mit seiner Konfiguration; alles darüber hinaus kostete eigenen Code, eigene Fixtures und Laufzeit, die
das Lastenheft nicht verlangt.

1. **Lockerung.** Das ist eine Lockerung im Sinn von `AGENTS.md` §3.6, und diese ADR ist die dort verlangte. Was
   verloren geht, steht als akzeptiertes Negativ mit Trigger in §Konsequenzen; ersetzt wird nichts davon durch eigenen
   Code.
2. **Prüfer.** `make architecture-check` fährt a-check (Image per Digest aus `a-check.mk`, netzlos, nur lesend) über
   den Arbeitsbaum. Der Exit von a-check ist der Exit des Gates (0, 1, 2 nach
   [`SPEC-121`](../../../spec/specification.md#spec-121--geschlossene-mengen-und-ergebnisstatus) Nr. 4); ein
   Startfehler von Docker (125 bis 127) ist Exit 2. Die Ausgabe `pfad:zeile: regel: meldung` ist der Bericht und
   liegt zusätzlich unter `build/reports/architecture-check/`. Die Regel ist der Regelname von a-check.
3. **Was `.a-check.yml` trägt**, als einzige Quelle der Regeln des Gates:
   - a) Schichten und Kanten nach [ADR-0068](0068-rollen-der-schichten-und-regel-id-im-architecture-check.md) Nr. 1
     und 2: Importe gegen die HEX-Richtungen.
   - b) `tech`: Technik im Hexagon und in fremden Adaptern.
   - c) `constructs`: Schnittstellen mit einem Port-Namen aus
     [`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis) Nr. 1 außerhalb der
     Port-Module, und ein Paket der zweiten Rolle in einem Modul ohne zweite Rolle (Nr. 2 c)).
   - d) `shapes` je `build.gradle.kts` eines Moduls: Die erlaubten Projektkanten und Fremdkoordinaten stehen als
     Allowlist je Modul; jede andere Kante ist `shape-unlisted`. Weil jede erlaubte Kante nach innen zeigt, entsteht
     kein Zyklus, ohne dass eine Allowlist verletzt wird; Gradle selbst bricht `make test` bei einem Zyklus zwischen
     Projekten ab.
   - e) `shapes` mit `mode: exact` auf `settings.gradle.kts`: Ein neues Modul ändert die Modulliste und damit
     `.a-check.yml`, wo es seine Schicht bekommt.
   - f) Kein `allow` und keine `markers.ignore_symbols`: Für `architecture-check` gibt es keine Ausnahme. Ein Befund
     wird behoben, oder die Regel ändert sich sichtbar in `.a-check.yml`. Damit trägt das Gate keine Ausnahme ohne
     Regel-ID, Owner, Begründung, Scope und Ablaufdatum
     ([`LH-QA-19`](../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung)).
     Die eine Prüfung dafür ist eine Zeile im Aufruf: Steht einer der beiden Schlüssel in `.a-check.yml`, endet das
     Gate mit Exit 2.

   Gradle-Task `architectureCheck`, die Klassen unter `build-logic/…/build/architecture/`, ArchUnit und die
   Regeldateien `rollen.txt`, `kanten.txt`, `verzeichnisse.txt`, `technik.txt` und `ausnahmen.txt` entfallen; ihr
   Inhalt, soweit er bleibt, steht in `.a-check.yml`.
4. **Negative Beispiele.** Sie belegen unsere Konfiguration, nicht a-check; was die Tests von a-check decken,
   wiederholt kein Beispiel. Ein einziger a-check-Lauf über eine Kopie des Arbeitsbaums, über die die Beispieldateien
   gelegt sind; jeder Verstoß liegt in eigenen Dateien, eine Build-Datei ersetzt das Beispiel ganz. Verglichen wird die
   Befundmenge als Ganzes mit der erwarteten Menge `pfad:zeile: regel`; jede erwartete Zeile trägt die Kennung ihres
   Beispiels. Der Satz:
   - Import im Kern je Technik aus
     [`LH-FA-20`](../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln): Spring,
     Micronaut, Kafka, NATS, JPA;
   - Kern importiert einen Adapter; Kern importiert ein IAM-Modul; Driving Adapter importiert einen Driven Adapter;
     Driven Adapter importiert einen Driving Adapter;
   - Schnittstelle mit Port-Namen außerhalb der Port-Module;
   - verbotene Projektkante in der Build-Datei eines Kern-Moduls, verbotene Fremdkoordinate in der eines Fachmoduls.

   Das sind zwölf Beispiele in **einem** Lauf; einen zweiten gibt es nicht. Ein Beispiel mit Exit 2 belegte das
   Verhalten von a-check bei kaputter Konfiguration, und das decken dessen Tests. Ändert sich, was ein Beispiel trifft,
   ändert sich `.a-check.yml`, und der Lauf fährt neu.
5. **Stempel.** Die Beispiele sind eine Prüfeinheit mit eingechecktem Stempel, gebildet nach dem Entwurf 0070 (Form,
   Hash-Funktion, Merge, Stempel-Prüfung). Ihr Eingang ist der Prüfer, geschlossen aufgezählt: `.a-check.yml`, der
   aufgelöste Wert von `A_CHECK_REF`, das Aufrufskript, die Beispieldateien mit der erwarteten Menge und die
   Hash-Funktion samt Eingangsliste. Projektquellen und Build-Dateien des Repositorys sind kein Eingang: Den Baum prüft
   `architecture-check` in jedem `make gates`, und ein Beispiel trifft nur seine eigenen Dateien. `make gates`
   übernimmt bei gleichem Hash und fährt sonst. Einen Gegenlauf ohne Stempel gibt es nur, wenn sich die Hash-Funktion
   oder ihre Eingangsliste ändert; einen regelmäßigen Volllauf gibt es nicht, auch nicht zu Release oder Closure einer
   Welle (Option F). Als Netz gegen einen Fehler im Hash fährt jedes `make gates` eine **rotierende Stichprobe** von
   k = 3 gestempelten Einheiten nach und schreibt ihre Stempel neu; weicht eine ab, ist das Exit 1 mit Einheit und
   Stempel. Die Auswahl rotiert über die Commits (Rang der Einheit aus dem Hash von Kennung und `HEAD`), nicht über das
   Alter: Ein Stempel trägt keine Zeit, und ein Nachlauf mit gleichem Ergebnis ändert die Datei nicht; „die ältesten“
   blieben dieselben. Bis die Stempel umgesetzt sind, fährt der Lauf in jedem `make gates`; das hält die Umstellung
   nicht auf.
6. **Lesart des Lastenhefts.** Die Allowlists je Build-Datei sind die Abhängigkeitsprüfung des Build-Systems und
   prüfen die Kanten des Abhängigkeitsgraphen des Builds; Zyklen blockiert dazu Gradle selbst. Die Ausgabe von a-check
   nennt Datei, Zeile, Regel und Import, also eine identifizierbare Regelverletzung. Die Beispiele sind die
   Negativ- und Fail-Fixtures. Ohne Ausnahmen ist keine abgelaufen. Damit berührt die Vereinfachung keine Anforderung
   des Lastenhefts. Liest das Review eine Stelle strenger, folgt eine Änderung am Lastenheft nach §Konsequenzen; sie
   hält die Annahme dieser ADR nicht auf.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Heutiger Aufbau: a-check, Gradle-Projektgraph, ArchUnit, Überführung, 48 Fixtures je eigener Kopie mit Gradle | Schärfste Prüfung: Namen ohne Import, Standardimporte, Implementieren und Aufrufen, Kanten aus Plugins; Bericht und Regel-IDs wie spezifiziert; Ausnahmen nach Vertrag | ≈ 10 bis 11 s je Gate-Lauf, 614 bis 644 s je Fixture-Lauf; drei Prüfer, rund 1 000 Zeilen Kotlin und fünf Regeldateien zu pflegen; die Vorgabe „Framework vor Gates“ verfehlt |
| B — a-check und ein dünnes Skript ohne Gradle für Bericht, Regel-ID, Ausnahmen, Prüfaufbau und Modulgraph; kein Bytecode; Fixtures in zwei Läufen | Hält die Berichtsform, Regel-IDs und Ausnahmen der Spezifikation ohne Spec-Änderung bis auf den Bytecode; ≈ 1 bis 2 s | Eigenbau in Bash und `awk` für JSON, JUnit XML, Ausnahmen und Graph, mit eigenen Fixtures, die ihn prüfen; dieselbe Lockerung beim Bytecode; mehr Pflege für Formen, die das Lastenheft nicht verlangt |
| C — B, dazu Bytecode allein für die Nutzung an der Grenze (`HEX-05`) | Hält `HEX-05` nach [`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis) Nr. 5 | Behält Gradle, Übersetzen, ArchUnit und Kotlin-Code für vier Fälle; im heutigen Baum deklariert kein Modul außer den Port-Modulen eine Schnittstelle ([ADR-0067](0067-port-module-und-domain-modelle.md)) |
| **D — a-check allein, Allowlists der Build-Dateien in `.a-check.yml`, keine Ausnahmen, zwölf Beispiele in einem Lauf unter einem Stempel (gewählt)** | Ein Prüfer, eine Regelquelle, kein Gradle; ≈ 0,5 bis 1 s je Gate-Lauf, ≈ 1 s für die Beispiele nur bei Änderung des Prüfers; das Lastenheft bleibt erfüllt; was fehlt, ist an a-check adressiert | Berichtsform, Regel-IDs, Ausnahmen, Bytecode und Prüfaufbau der Spezifikation entfallen für dieses Gate; die Spezifikation zieht nach; ein Befund ohne Ausnahmeweg zwingt zur Änderung von Code oder Regel |

Gegenlauf gegen einen Fehler im Hash der Stempel:

| Option | Pro | Contra |
|---|---|---|
| E — Volllauf zu festen Zeitpunkten (Release, Closure einer Welle) | Findet jeden veralteten Stempel zu einem bekannten Zeitpunkt | Bei den Test-Einheiten des Entwurfs 0070 lange Läufe, die die Vorgabe vermeiden will; ein Fund kommt spät und ohne Bezug zum Commit, der ihn verursacht hat |
| **F — Rotierende Stichprobe k = 3 je `make gates`, Gegenlauf nur bei Änderung der Hash-Funktion oder ihrer Eingangsliste (gewählt)** | Festes, kleines Budget; über die Commits kommt jede Einheit an die Reihe; ein Fund fällt im Lauf eines Commits auf | Ein verdeckter Eingang hält ein falsches `PASS`, bis seine Einheit an der Reihe ist |
| G — Kein Gegenlauf, allein die Selbstprobe der Hash-Funktion | Kein Laufzeitanteil | Die Selbstprobe prüft die Funktion an einem festen Baum, nicht die Vollständigkeit ihrer Eingangsliste; ein Eingang außerhalb bliebe dauerhaft unentdeckt |

## Konsequenzen

- Positiv: `make architecture-check` erwartet ≈ 0,5 bis 1 s statt ≈ 10 bis 11 s (geschätzt aus 0,2 bis 0,4 s für
  a-check und dem Start des Containers); die Beispiele ≈ 1 s in einem Lauf und nur bei Änderung des Prüfers statt 614
  bis 644 s in jedem Lauf. Kein eigener Prüfcode, eine Regelquelle.
- Negativ (Quelle Spezifikation): Kein Bytecode. Ausgeschriebene Namen ohne Import, Kotlin-Standardimporte,
  inferierte Typen und die geschlossene Liste der Typmodule
  ([`SPEC-076`](../../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check) d)) sieht kein
  Prüfer; ein Port ohne Namen aus der Aufzählung, den eine Klasse außerhalb des Hexagons implementiert oder aufruft,
  und die Schnittstelle eines Adaptermoduls neben einer anderen Kante bleiben ohne `HEX-05`
  ([`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis) Nr. 5,
  [ADR-0067](0067-port-module-und-domain-modelle.md) Nr. 7 b)). Fixtures, die damit entfallen: `BYTECODE-JDBC`,
  `BYTECODE-ZWEITE-ROLLE`, `TYPMODUL-JDK`, `TYPMODUL-JAVA-LANG`, `HEX-05-ADAPTER-SCHNITTSTELLE`,
  `HEX-05-ADAPTER-SCHNITTSTELLE-KERN`, `HEX05-GRENZE-DOMAIN`, `HEX05-GRENZE-KOMPOSITION`. Akzeptiert: Ein Name ohne
  Import braucht eine Kante, die die Allowlist prüft und ohne die nicht übersetzt wird; einen neuen öffentlichen Port
  sieht das `DesignReview` ([`SPEC-077`](../../../spec/specification.md#spec-077--solid-heuristik-und-review-record)).
  Trigger: ein Fall im Review, F4 oder F10 in a-check.
- Negativ (Quelle Spezifikation): Der Bericht ist Text, kein JSON und kein JUnit XML
  ([`SPEC-081`](../../../spec/specification.md#spec-081--ci-gates-und-reports)), die Regel ist der Regelname von
  a-check statt `HEX-nn` ([`SPEC-075`](../../../spec/specification.md#spec-075--architecture-rule-record),
  [`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis) Nr. 3 und 4); dieselbe Kante
  heißt je nach Schicht `app-impurity` oder `wrong-direction`, ein Befund der Allowlist `shape-unlisted` und nennt den
  ganzen Block. Akzeptiert: Datei, Zeile und Import machen die Verletzung identifizierbar. Trigger: F1 und F3.
- Negativ (Quelle Spezifikation): Keine Ausnahme für `architecture-check`
  ([`SPEC-080`](../../../spec/specification.md#spec-080--architektur-ausnahmevertrag), `ARCH-NEG-06`). Ein Fehlbefund
  blockiert, bis Code oder Regel geändert sind. Trigger: der erste Befund, der eine befristete Ausnahme bräuchte; dann
  F2 in a-check oder eine Folge-ADR.
- Negativ (Quelle Spezifikation): Kein Prüfaufbau. Ein Modul, das `.a-check.yml` keiner Schicht zuordnet, prüft a-check
  still nicht ([`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis) Nr. 2: „Exit 2“);
  der Pin auf `settings.gradle.kts` zwingt nur, `.a-check.yml` beim Anlegen anzufassen. Rollen und Port-Namen in
  `.a-check.yml` gleicht kein Lauf gegen die Spezifikation ab. Trigger: ein Fall im Review oder F7.
- Negativ (Quelle Spezifikation): Kanten, die ein Plugin aus `build-logic`, die Wurzel-Build-Datei oder ein
  `apply(from = …)` einträgt, sieht die Allowlist nicht (Probe a8 der Abdeckungstabelle); die Matrizen
  ([`SPEC-061`](../../../spec/specification.md#spec-061--modul-abhängigkeitsregeln)) stehen als Regex je Modul in
  `.a-check.yml`. Akzeptiert: Ein Import über eine solche Kante meldet a-check. Trigger: ein Fall im Review oder F5.
- Negativ (Quelle Spezifikation): Von den Fällen in
  [`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures) bleiben die zwölf Beispiele;
  Zyklen belegt Gradle (`ARCH-NEG-02`), Fälle je Variante (Technik-Klassen, Micrometer, Typmodule, Gegenproben,
  Prüfaufbau) entfallen.
- Negativ: Ein verdeckter Eingang des Laufs außerhalb des Prüfers hält ein übernommenes `PASS`, bis die Stichprobe die
  Einheit trifft (Option F). Ein Fund ist Trigger.
- Folgepflicht (Spezifikation, vor der Umsetzung): die Spezifikation folgt dieser
  Entscheidung — [`SPEC-075`](../../../spec/specification.md#spec-075--architecture-rule-record) (Regel eines Befunds
  von `architecture-check` ist der Regelname von a-check);
  [`SPEC-076`](../../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check) (Einleitung:
  Allowlists der Build-Dateien und Importe; b): Zyklen auch über den Build; d): Typmodule über Importe und
  Koordinaten; Satz zu den Regel-IDs);
  [`SPEC-080`](../../../spec/specification.md#spec-080--architektur-ausnahmevertrag) (gilt nicht für
  `architecture-check`); [`SPEC-081`](../../../spec/specification.md#spec-081--ci-gates-und-reports) (Bericht
  von `architecture-check` ist die Textausgabe);
  [`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures) (die zwölf Beispiele in einem
  Lauf, Vergleich der Menge, `ARCH-NEG-02` über den Build, `ARCH-NEG-06` entfällt, statt „Testprojekt, das nur die
  genannte Kante einführt“); [`SPEC-111`](../../../spec/specification.md#spec-111--solid-regelmatrix)
  (`SOLID-DIP-01` ohne Bytecode; Berichtsform ohne `architecture-check`);
  [`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis) Nr. 2 (Modul ohne Rolle),
  Nr. 3 (`HEX-01` ohne „im Bytecode“, die HEX-Regeln als Regeln, nicht als Kennungen im Bericht), Nr. 4 (Prüfung und
  Bericht: a-check) und Nr. 5 (Nutzung an der Grenze und Schnittstelle eines Adaptermoduls hält das Review, das Gate
  den Namen nach Nr. 1); das übernommene Ergebnis als `PASS` mit Herkunft gegenüber
  [`SPEC-121`](../../../spec/specification.md#spec-121--geschlossene-mengen-und-ergebnisstatus) Nr. 2 im Eintrag, den
  der Entwurf 0070 verlangt. [`SPEC-022`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) bleibt.
- Folgepflicht (Lastenheft, Draft): nach Nr. 6 keine. Liest das Review eine Stelle strenger — etwa „Fail-Fixtures“
  in [`LH-QA-15`](../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene) als Fixture je
  Variante oder „Abhängigkeitsgraph des Builds“ als ausgewerteten Graph —, passt eine eigene, reviewte Änderung am
  Lastenheft die Messmethode an, ohne Change Request und ohne die Annahme dieser ADR aufzuhalten.
- Folgepflicht ([ADR-0068](0068-rollen-der-schichten-und-regel-id-im-architecture-check.md), Proposed, vor ihrer
  Annahme): Nr. 1 und 2 (Rollen und Kanten der Schichten) bleiben; Nr. 3 und 4 (Regel-ID aus den Rollen, Menge der
  bekannten Regelnamen) entfallen mit der Überführung, ebenso die Ableitung `HEX-05` für Kern → Typmodul im Modulgraph
  und die Fixtures ihrer Fitness Function außer dem Fall, der in die Beispiele geht.
- Folgepflicht ([ADR-0067](0067-port-module-und-domain-modelle.md), Proposed, vor ihrer Annahme): Nr. 7 b) bleibt
  Begriffsbestimmung und ist keine Prüfung des Gates; die Zeile „Hexagon-Regeln je Modul“ der Fitness Function und die
  Folgepflicht zu Fällen nach Nr. 7 b) ziehen nach.
- Folgepflicht (Entwurf 0070, anderer Zweig, Proposed; hier nicht geändert, blockiert diese ADR nicht): Die Stempel
  der Beispiele werden nach 0070 gebildet; ist 0070 bei der Umsetzung nicht `Accepted`, läuft der Satz ungestempelt in
  jedem `make gates`. 0070 zieht vor seiner Annahme nach: Nr. 2 b) und Nr. 6 und 7 für die Fixtures (eine Einheit,
  Eingang nach Nr. 5 dieser ADR, ohne Rahmen von Gradle) und Nr. 10 (kein Volllauf; Stichprobe und Gegenlauf nach
  Nr. 5 dieser ADR), auch für die Test-Tasks. Liegen beide ADRs auf `main`, wird die Nennung „Entwurf 0070“ hier ein
  Link (Referenz-Nachzug).
- Folgepflicht (Code und Harness): `tools/repo/architecture-check.sh` ohne Gradle nach Nr. 2 und 3 f);
  `architecture-fixtures.sh` fährt den einen Lauf nach Nr. 4; `.a-check.yml` mit `shapes` nach Nr. 3 d) und e); Task,
  Plugin `openiam.architecture`, Kotlin-Code, ArchUnit-Pin, die fünf Regeldateien und die 48 Fixtures entfernt;
  `harness/sensors/architecture-check.md` und die Zeile in `harness/README.md` §Sensors nennen diese ADR.
- Folgepflicht (an a-check, Issues schreibt eine andere Maschine), nach Priorität, mit der Entscheidung, die daran
  hängt: **P1** F2 (Ausnahmen als Vertrag; öffnet den Ausnahmeweg nach `SPEC-080` wieder), F7 (Abdeckung als Befund;
  ein Modul ohne Schicht wird Exit 2), F5 (Kanten aus Build-Dateien; ersetzt die Regex je Modul und nennt die Kante
  statt des Blocks). **P2** F1 und F3 (JSON/JUnit, Regel-ID und Schichten je Befund; Berichtsform und `HEX-nn` nach
  `SPEC-081` und `SPEC-075` zurück), F10 Teil 1 (Deklarationsart, „implementiert“; hebt drei der vier
  `HEX-05`-Negative), F4 (Namen ohne Import; hebt vier Negative). **P3** F6 (Zyklen; Gradle trägt sie), F9 (Allowlist
  je Schicht; Typmodule), F11 (Symbol im `construct-leak`), F8 (Globs mit `**` in der Mitte), F10 Teil 2 („ruft auf“,
  inferierte Typen; stößt an die Textheuristik von a-check).

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| a-check über den Arbeitsbaum | Grün auf dem Baum; kein Gradle-Aufruf im Gate | `make architecture-check` |
| Aufruf von a-check | `allow` oder `markers.ignore_symbols` in `.a-check.yml` ergibt Exit 2 | `make architecture-check` |
| `shapes` auf `settings.gradle.kts` | Ein neues Modul ohne Änderung an `.a-check.yml` ergibt `shape-unlisted` | `make architecture-check` |
| Negative Beispiele, ein Lauf | Die Befundmenge gleicht der erwarteten Menge `pfad:zeile: regel` der zwölf Beispiele. Rot machen ihn etwa: `org.springframework` aus `tech` entfernt, eine Kante vom Kern zu einer Adapterschicht in `edges` erlaubt, `blf-persistence-postgresql` in die Allowlist von `blf-engine` aufgenommen | `make architecture-fixtures` |
| Gradle | Ein Zyklus zwischen Projekten bricht das Übersetzen ab (Verhalten von Gradle, kein eigenes Beispiel) | `make test` |
| Stempel der Beispiele | Ein geändertes Byte in jedem Eingang aus Nr. 5 ändert den Hash; eine Änderung an Projektquellen, Build-Dateien des Repositorys oder `build-logic/` ändert ihn nicht | Stempel-Prüfung nach Entwurf 0070 |
| Stichprobe | Eine gestempelte Einheit mit passendem Hash, deren Nachlauf nicht `PASS` ist, macht `make gates` rot (Exit 1) | `make gates` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- a-check F2, F7, F5, F1/F3, F4 oder F10 liefert (Messgröße: Release-Notes beim Wechsel des Pins); dann kehrt die
  zugehörige Form der Spezifikation über a-check zurück;
- ein Befund eine befristete Ausnahme bräuchte (Messgröße: ein Fall);
- ein Review eine Verletzung findet, die eine akzeptierte Lücke durchlässt — Name ohne Import, Port an der Nutzung an
  der Grenze, Kante aus einem Plugin, Modul ohne Schicht (Messgröße: ein Fall);
- das Review eine Stelle des Lastenhefts strenger liest als Nr. 6 (Messgröße: ein Befund im Review);
- `make architecture-check` länger als 3 s braucht (Messgröße: Wandzeit auf dem Rechner der Messung oben);
- die Stichprobe einen Stempel findet, dessen Nachlauf nicht `PASS` ist (Messgröße: ein Fall).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-01 | Proposed. Anlass: Auftrag des Operators der Maschinengruppe, mit a-check auszukommen, und die Abdeckungstabelle zu a-check `v0.24.0`. Architect-Lauf auf w1. Reihenfolge der Umsetzung: zuerst die Umstellung auf a-check im für `wave-001` reservierten `slice-047` (Rest des Architektur-Gates), danach die Stempel in `slice-046` | [`belege/0014/a-check-abdeckung/`](belege/0014/a-check-abdeckung/README.md) |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
