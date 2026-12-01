# ADR-0069: a-check allein als Prüfer von `architecture-check`

**Status:** Accepted

**Datum:** 2026-12-01

**Autor:** Claude Code (Architect) — geschrieben von einem Architect-Lauf auf der Maschine w1. Der Nachzug „Kanten in
ein Typmodul“ (Befund V-2) von [ADR-0068](0068-rollen-der-schichten-und-regel-id-im-architecture-check.md) entstand
ebenfalls auf w1, in einem getrennten Kontext. Die Fassung nach der Durchsicht schrieb ein weiterer Architect-Lauf, der
die erste Fassung nicht geschrieben hat (§Durchsicht).

**Supersedes:** [ADR-0014](0014-solid-und-architecture-fitness-functions.md) und
[ADR-0001](0001-hexagonale-kotlin-module.md), jede allein in den Stellen, die §Umfang der Ablösung einzeln mit dem
Ausgang „abgelöst“ nennt. Was dort „weiter erfüllt“ heißt oder nicht genannt ist, gilt unverändert, darunter die Wahl
von a-check, die Abbildung seines Exit-Verhaltens, `make solid-check` samt Ausnahmevertrag, `make contract-test` und
der ABI-Diff.

**Bezug:**
[`LH-QA-04`](../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
[`LH-QA-15`](../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
[`LH-QA-19`](../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung),
[`LH-FA-20`](../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln),
[`LH-FA-01`](../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code),
[`LH-RB-03`](../../../spec/lastenheft.md#lh-rb-03--telemetrie-über-otlp),
[ADR-0014](0014-solid-und-architecture-fitness-functions.md), [ADR-0001](0001-hexagonale-kotlin-module.md),
[ADR-0068](0068-rollen-der-schichten-und-regel-id-im-architecture-check.md),
[ADR-0067](0067-port-module-und-domain-modelle.md), [ADR-0063](0063-gepinnte-werkzeuge-und-testumgebungen.md)

**Schärft:** [`SPEC-022`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge),
[`LH-FA-20.a`](../../../spec/specification.md#lh-fa-20a--architecture-fitness-functions),
[`SPEC-057`](../../../spec/specification.md#spec-057--security-testkatalog-und-erwartete-orakel),
[`SPEC-061`](../../../spec/specification.md#spec-061--modul-abhängigkeitsregeln),
[`SPEC-065`](../../../spec/specification.md#spec-065--publikations--und-bom-gates),
[`SPEC-066`](../../../spec/specification.md#spec-066--negative-publikationsfixtures),
[`SPEC-075`](../../../spec/specification.md#spec-075--architecture-rule-record),
[`SPEC-076`](../../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check),
[`SPEC-080`](../../../spec/specification.md#spec-080--architektur-ausnahmevertrag),
[`SPEC-081`](../../../spec/specification.md#spec-081--ci-gates-und-reports),
[`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures),
[`SPEC-111`](../../../spec/specification.md#spec-111--solid-regelmatrix),
[`SPEC-113`](../../../spec/specification.md#spec-113--stride-risikoregister),
[`SPEC-121`](../../../spec/specification.md#spec-121--geschlossene-mengen-und-ergebnisstatus),
[`SPEC-253`](../../../spec/specification.md#spec-253--typdeklaration-und-registrierung),
[`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis),
[`SPEC-280`](../../../spec/specification.md#spec-280--rückverfolgbarkeit-lastenheft--spezifikation),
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
als F1 bis F11. Probe b zeigt, dass `constructs` mit `match: regex` ausgeschriebene Namen ohne Import trifft — in der
einzeiligen Form, nicht über Zeilen umbrochen, und auch in Zeichenketten (Fehlbefund).

Vorgaben des Operators: Ziel ist, mit a-check auszukommen; fehlt a-check eine Funktion, geht ein Issue an das Projekt
von a-check. „Es geht nicht um ein 100 % sicheres Gate. Ziel ist, ein Framework zu erstellen, und nicht 80 % der Zeit
mit Gates zu verbringen.“ Die Fixtures waren für den Gradle-Teil da und entfallen mit ihm. Die Spezifikation folgt der
Entscheidung, nicht umgekehrt. Prüfeinheiten bekommen eingecheckte, feingranulare Stempel; die Form beschreibt
[ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) „Eingecheckte Stempel je Prüfeinheit“, ohne regelmäßigen
Volllauf. Die Issues an a-check sind angelegt: F1 #17, F2 #13, F3 #18, F4 #20, F5 #15, F6 #21, F7 #14, F8 #24, F9 #16,
F10 #19, F11 #22, dazu #23 (ein Muster in `constructs` trifft auch Zeichenketten).

Was das **Lastenheft** verlangt — eine ADR vereinfacht es nicht, und sie liest es nicht weicher, als es dasteht; es ist
Draft, und eine Änderung daran ist eine eigene, reviewte Änderung, kein Nebenprodukt eines Slice:

- [`LH-QA-04`](../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung):
  Domain-Module unabhängig von Frameworks, Adaptern, Datenbank-, Messaging- und Telemetrie-Clients;
  Abhängigkeitsprüfung des Build-Systems, automatisierte Import- und Architekturtests; eine bewusst eingeführte
  verbotene Abhängigkeit lässt den Check fehlschlagen.
- [`LH-QA-15`](../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene): keine Modulzyklen, Kern
  ohne IAM, Spring, Micronaut, Kafka, NATS, Kubernetes und technische Adapter; Abhängigkeitsgraph des Builds,
  Architekturregel-Tests, Fail-Fixtures mit verbotener Abhängigkeit.
- [`LH-QA-19`](../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung):
  verbotene Abhängigkeiten und Zyklen blockieren Pull Requests; technische Ausnahmen tragen Regel-ID, Owner,
  Begründung, Scope und Ablaufdatum; eine abgelaufene führt zum Gate-Fehler; Negativfixtures.
- [`LH-FA-20`](../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln): ein Kernmodul, das
  Spring, Micronaut, Kafka, NATS oder JPA importiert, oder ein Connector, der kundenspezifische
  Berechtigungsentscheidungen ausführt, lässt das Architektur-Gate mit identifizierbarer Regelverletzung fehlschlagen;
  die befristete Ausnahme im Boundary-Fall betrifft den Komplexitätsschwellwert, also `solid-check`. Den Connector-Fall
  (`ARCH-NEG-07`, `HEX-06`) prüft auch der heutige Aufbau nicht maschinell; diese ADR ändert daran nichts.

JSON, JUnit XML, Regel-IDs der Form `HEX-nn`, Genehmiger einer Ausnahme, eine Prüfung im Bytecode und Fixtures je
Variante verlangt das Lastenheft nicht; sie stammen aus der **Spezifikation**, die fortschreibbar ist (die Stellen in
§Konsequenzen, Folgepflicht Spezifikation).

**Bedrohung.** [`SPEC-113`](../../../spec/specification.md#spec-113--stride-risikoregister) führt `THR-031` (Hoch):
ein Typmodul mit eingeschleuster Logik oder mit einer Abhängigkeit auf ein Adaptermodul. Ein Teil der Minderung ist
`ARCH-NEG-12` im `architecture-check`, geprüft über `SEC-26` (a)
([`SPEC-057`](../../../spec/specification.md#spec-057--security-testkatalog-und-erwartete-orakel)); heute begrenzt
allein die Bytecode-Regel ein Typmodul auf die geschlossene Liste der JDK-Typen nach
[`SPEC-076`](../../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check) d). Mit dem Bytecode
fällt diese Liste weg; Nr. 7 gibt der Bedrohung ihren Ausgang.

## Entscheidung

Wir wählen **a-check allein als Prüfer von `make architecture-check`, ohne Gradle, ohne Bytecode, ohne
Überführungsschritt und ohne Ausnahmen, mit `constructs` für ausgeschriebene Namen der JDK-Technik und einer Sperrliste
der Typmodule, dazu einen kleinen Satz negativer Beispiele in einem einzigen a-check-Lauf** (Option D). Grund ist die
Vorgabe „Framework vor Gates“: Die wesentlichen Hexagon-Regeln — Richtung der Importe, keine Technik im Hexagon,
verbotene Projektkanten, keine Zyklen, Ports in den Port-Modulen — hält a-check mit seiner Konfiguration; alles darüber
hinaus kostete eigenen Code, eigene Fixtures und Laufzeit, die das Lastenheft nicht verlangt.

1. **Lockerung.** Das ist eine Lockerung im Sinn von `AGENTS.md` §3.6, und diese ADR ist die dort verlangte. Was
   verloren geht, steht als akzeptiertes Negativ mit Trigger in §Konsequenzen; ersetzt wird nichts davon durch eigenen
   Prüfcode für Regeln.
2. **Prüfer.** `make architecture-check` fährt a-check (Image per Digest aus `a-check.mk`, netzlos, nur lesend) über
   den Arbeitsbaum. Der Exit von a-check ist der Exit des Gates (0, 1, 2 nach
   [`SPEC-121`](../../../spec/specification.md#spec-121--geschlossene-mengen-und-ergebnisstatus) Nr. 4); ein
   Startfehler von Docker (125 bis 127) ist Exit 2. Die Ausgabe `pfad:zeile: regel: meldung` ist der Bericht und
   liegt zusätzlich unter `build/reports/architecture-check/`. Die Regel ist der Regelname von a-check.
3. **Regelquellen.** `.a-check.yml` trägt die Regeln des Gates; dazu kommt allein die Sollform-Datei nach e):
   - a) Schichten und Kanten nach [ADR-0068](0068-rollen-der-schichten-und-regel-id-im-architecture-check.md) Nr. 1
     und 2: Importe gegen die HEX-Richtungen.
   - b) `tech`: Technik im Hexagon und in fremden Adaptern, an Importzeilen.
   - c) `constructs` mit `match: regex`, Zone je Muster der Ort, an dem das Muster erlaubt ist:
     - Schnittstellen mit einem Port-Namen aus
       [`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis) Nr. 1 außerhalb der
       Port-Module;
     - ein Paket der zweiten Rolle in einem Modul ohne zweite Rolle (Nr. 2 c));
     - ein Import oder ausgeschriebener Name in ein Paket `adapter.driving`/`adapter.driven` außerhalb solcher Pakete
       und der Komposition (Probe b, `Planer.kt`); Schicht-Globs mit `**` in der Mitte lösen als Ziel eines Imports
       nicht auf (F8, a-check-Issue #24), diese Kante sieht sonst kein Prüfer;
     - je JDK-Paket, das `tech` führt (`java.sql`, `javax.sql`, `javax.naming`, `com.sun.jndi`), ein Muster auf den
       ausgeschriebenen Namen, Zone die Adapter, denen `tech` die Technik zuordnet (Probe b, `Verbindung.kt`);
     - die **Sperrliste der Typmodule** nach Nr. 7: Muster auf Pakete und Namen, die ein Typmodul nicht nutzen darf,
       Zone die Liste aller übrigen Pfade (die Zone ist ein Teilstring des Dateipfads, kein Ausschluss).
       Jede neue Schicht kommt in diese Liste; trifft ein Eintrag auch den Pfad eines Typmoduls, ist die Sperrliste
       dort still aus. Darum liegt Beispiel 18 in jedem Typmodul.
   - d) `shapes` je `build.gradle.kts` eines Moduls: Die erlaubten Projektkanten und Fremdkoordinaten stehen als
     Allowlist je Modul; jede andere Kante ist `shape-unlisted`. Weil jede erlaubte Kante nach innen zeigt, entsteht
     kein Zyklus, ohne dass eine Allowlist verletzt wird; die Allowlist erfasst den ganzen `dependencies`-Block, auch
     Test-Konfigurationen. Gradle bricht bei einem Projektzyklus zusätzlich ab; darauf stützt sich das Gate nicht.
   - e) `shapes` mit `mode: exact` auf `settings.gradle.kts` gegen eine eingecheckte **Sollform-Datei** (`expect:`):
     Ein neues Modul ändert `settings.gradle.kts`, der Befund ist `shape-differs`, und die Sollform-Datei ändert sich
     sichtbar im selben Diff wie `.a-check.yml`. Dass das neue Modul dort eine Schicht bekommt, erzwingt das nicht
     (§Konsequenzen, Prüfaufbau).
   - f) **Keine Ausnahme.** Für `architecture-check` gibt es keine. Ausnahme heißt hier jede Konfiguration, die eine
     einzelne Datei, ein einzelnes Symbol oder eine einzelne Kante aus einer Regel nimmt: der Schlüssel `allow` auf
     oberster Ebene, `markers.ignore_symbols`, ein `exclude`-Glob unter ein Modulverzeichnis, eine Zone von `tech` oder
     `constructs`, die eine einzelne Datei oder Klasse nennt, ein Regex-Zweig einer `shapes`-Allowlist für eine
     einzelne verbotene Kante, ein Schicht-Glob, der eine Datei auslässt. Die beiden Schlüssel `allow` (oberste Ebene;
     `allow` innerhalb von `shapes` ist die Allowlist) und `markers.ignore_symbols` prüft der Aufruf: Steht einer da,
     endet das Gate vor dem Start von a-check mit Exit 2. Die übrigen Formen hält das Review: Jeder Diff an
     `.a-check.yml` oder an der Sollform-Datei ist eine Änderung der Architekturregel und wird gegen diese Bestimmung
     gelesen. Damit trägt das Gate keine Ausnahme ohne Regel-ID, Owner, Begründung, Scope und Ablaufdatum
     ([`LH-QA-19`](../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung)).

   Gradle-Task `architectureCheck`, die Klassen unter `build-logic/…/build/architecture/`, ArchUnit und die
   Regeldateien `rollen.txt`, `kanten.txt`, `verzeichnisse.txt`, `technik.txt` und `ausnahmen.txt` entfallen; ihr
   Inhalt, soweit er bleibt, steht in `.a-check.yml`.
4. **Negative Beispiele.** Sie belegen unsere Konfiguration, nicht a-check; was die Tests von a-check decken,
   wiederholt kein Beispiel. Ein einziger a-check-Lauf über eine Kopie des Arbeitsbaums, über die die Beispieldateien
   gelegt sind; jeder Verstoß liegt in eigenen Dateien, eine Build-Datei ersetzt das Beispiel ganz. Verglichen wird die
   Befundmenge als Ganzes mit der erwarteten Menge `pfad:zeile: regel`; jede erwartete Zeile trägt die Kennung ihres
   Beispiels. Der Satz, je Beispiel mit dem Fall aus
   [`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures), den es belegt:
   - 1–5: Import im Kern je Technik aus
     [`LH-FA-20`](../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln): Spring,
     Micronaut, Kafka, NATS, JPA (`ARCH-NEG-01`);
   - 6: Kern importiert einen Adapter (`ARCH-NEG-14`); 7: Kern importiert ein IAM-Modul (`ARCH-NEG-09`); 8: Driving
     Adapter importiert einen Driven Adapter (`ARCH-NEG-15`); 9: Driven Adapter importiert einen Driving Adapter
     (`ARCH-NEG-16`);
   - 10: Schnittstelle mit Port-Namen außerhalb der Port-Module (`ARCH-NEG-17`);
   - 11: Build-Datei von `blf-api` mit einer Kante zu einem Modul, das von `blf-api` abhängt — die Kante schlösse
     einen Zyklus (`ARCH-NEG-02`);
   - 12: Build-Datei eines Fachmoduls mit der Koordinate einer Client-Bibliothek eines Provisionierungsziels
     (`ARCH-NEG-10`);
   - 13: ein Fachmodul importiert einen Vendor-Exporter für Telemetrie (`ARCH-NEG-08`);
   - 14: Build-Datei von `open-iam-access` mit einer Kante zu `open-iam-governance` (`ARCH-NEG-18`);
   - 15: `open-iam-domain` importiert eine Klasse aus `blf-engine` (`ARCH-NEG-21`);
   - 16: ein Connector importiert eine Klasse aus `open-iam-provisioning` (`ARCH-NEG-22`);
   - 17: ausgeschriebener Name `java.sql.Connection` ohne Import im Kern (Nr. 3 c), JDK-Technik);
   - 18: ausgeschriebener Name eines gesperrten JDK-Typs, je Typmodul eine Datei (Nr. 7, `ARCH-NEG-12`);
   - 19: die Hauptrolle von `blf-engine` importiert eine Klasse aus ihrem Paket `adapter.driving` (Nr. 3 c)).

   Das sind neunzehn Beispiele in **einem** a-check-Lauf; einen zweiten gibt es nicht. Jedes über die ersten zwölf
   hinaus ist eine Datei im selben Lauf und belegt eine eigene Zeile von `.a-check.yml`, die sonst kein Beispiel
   trifft. Ein Beispiel mit Exit 2 von a-check belegte dessen Verhalten bei kaputter Konfiguration, und das decken
   dessen Tests. Die Prüfung der Schlüssel nach Nr. 3 f) ist dagegen unser Code: Der Lauf ruft das Aufrufskript einmal
   mit einer Konfiguration, die `allow` trägt, und erwartet Exit 2 vor dem Start von a-check — kein zweiter
   a-check-Lauf. Ändert sich, was ein Beispiel trifft, ändert sich `.a-check.yml`, und der Lauf fährt neu.
5. **Stempel.** Die Beispiele sind eine Prüfeinheit mit eingechecktem Stempel nach
   [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) (Form,
   Hash-Funktion, Merge, Stempel-Prüfung). Ihr Eingang ist alles, was der Lauf liest, geschlossen aufgezählt:
   `.a-check.yml`, die Sollform-Datei nach Nr. 3 e), der aufgelöste Wert von `A_CHECK_REF`, Aufrufskript und Skript
   des Laufs, die Beispieldateien mit der erwarteten Menge, die Hash-Funktion samt Eingangsliste — und vom Arbeitsbaum
   die Dateien, die a-check in der Kopie liest: die Quellen unter den `roots` und die Dateien der `files`-Globs der
   `shapes`. Die Projektquellen gehören dazu, weil a-check jeden Import gegen die real liegenden Dateien auflöst und
   jeder `files`-Glob in der Kopie treffen muss; ein Umbau, der ein Importziel eines Beispiels verschiebt, ändert die
   Befundmenge. Der Stempel hält darum nur über Commits, die keine dieser Dateien ändern, etwa reine Doku-Commits;
   sonst fährt der Lauf (≈ 1 s). Gegenlauf, Stichprobe und das Verhalten gestempelter Einheiten zum Release entscheidet
   [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) für alle Einheiten, nicht diese ADR. Bis die Stempel
   umgesetzt sind, fährt der Lauf in jedem `make gates`.
6. **Lesart des Lastenhefts.** Diese ADR liest die Messmethoden so, und die Lesart ist Teil dessen, was ihre Annahme
   bestätigt:
   - „Abhängigkeitsprüfung des Build-Systems“ und „Abhängigkeitsgraph des Builds“
     ([`LH-QA-04`](../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
     [`LH-QA-15`](../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
     [`LH-QA-19`](../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung)):
     die Allowlists über die Kanten, die die Build-Datei jedes Moduls deklariert, nicht der von Gradle ausgewertete
     Graph.
   - „Bewusst eingeführte verbotene Abhängigkeit lässt den Check fehlschlagen“
     ([`LH-QA-04`](../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung)):
     erfüllt für jede Form, in der die Abhängigkeit im Modul selbst entsteht — Import, ausgeschriebener Name einer
     JDK-Technik oder eines Pakets der zweiten Rolle, Projektkante oder Fremdkoordinate in seiner Build-Datei. Ein
     ausgeschriebener Name einer anderen Technik oder eines anderen Moduls übersetzt nur mit einer Kante, die die
     Allowlist meldet. **Nicht** erfüllt für: einen über Zeilen umbrochenen Namen, einen Namen ohne Import zu einem
     Modul hinter einer erlaubten, aber rollenwidrigen Kante, eine Kante aus einem Plugin, der Wurzel-Build-Datei oder
     `apply(from = …)`, den Tausch einer Koordinate im Versionskatalog. Diese ADR liest die Messmethode als Probe mit
     einer Abhängigkeit, die im Modul eingeführt wird; die genannten Formen sind akzeptierte Negative (§Konsequenzen).
   - „Fail-Fixtures“, „Negativfixtures“: die Beispiele nach Nr. 4, je Fall von
     [`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures) eines, nicht je Variante.
   - „Abgelaufene Ausnahmen führen zum Gate-Fehler“
     ([`LH-QA-19`](../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung)):
     `architecture-check` kennt keine Ausnahme; der Ausnahmevertrag und `ARCH-NEG-06` liegen bei `make solid-check`,
     dem einzigen Gate mit Ausnahmen.
   - „Identifizierbare Regelverletzung“
     ([`LH-FA-20`](../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln)): Datei, Zeile,
     Regelname und Import bzw. Muster oder Block der Befundzeile.

   Das Lastenheft geht dieser ADR vor. Liest das Review oder der Operator eine dieser Stellen strenger, wird die ADR
   nicht angenommen, bevor entweder eine eigene, reviewte Änderung am Lastenheft die Messmethode anpasst oder diese ADR
   die strengere Lesart trägt.
7. **Ausgang für `THR-031`: gemindert mit Grenze**
   ([`SPEC-039`](../../../spec/specification.md#spec-039--threat-record)). Der Teil „Abhängigkeit auf ein
   Adaptermodul“ bleibt voll geprüft: Die Allowlist der Build-Datei eines Typmoduls kennt nur `blf-api` und Kotlin,
   und die Schicht der Typmodule hat allein die Kante zu `kern-port`. Der Teil „Zugriff auf Datei, Netz, Datenbank,
   Reflection“ wird herabgestuft — von der geschlossenen Liste zulässiger Typen im Bytecode auf eine **Sperrliste im
   Quelltext** (Nr. 3 c)): `java.sql`, `javax.`, `java.io`, `java.nio`, `java.net`, `java.lang.reflect`,
   `java.lang.invoke`, `kotlin.reflect.full`, `jdk.`, `sun.`, `com.sun.`, in Import oder ausgeschriebenem Namen, und
   die Namen aus `java.lang`, die ohne Import Wirkung haben (`Thread`, `Runtime`, `ProcessBuilder`, `System`,
   `ClassLoader`, `Class.forName`), in der Form eines Aufrufs. Die genaue Liste steht in `.a-check.yml`, die Grenze in
   §Konsequenzen. Nach bestandenem `SEC-26` setzt der Security Owner `residualRisk` nach SPEC-039 fest; einen Rest,
   der danach hoch bleibt, nimmt er in einem eigenen `RiskAcceptance`-Record nach
   [`SPEC-056`](../../../spec/specification.md#spec-056--risikoakzeptanz-und-ausnahmeregel) an, befristet nach
   [`SPEC-202`](../../../spec/specification.md#spec-202--rollen-und-freigaben) Nr. 4. Die Annahme dieser ADR ist keine
   Risikoakzeptanz. Logik im Typmodul (Methoden mit Rumpf, `init`-Blöcke,
   [`SPEC-253`](../../../spec/specification.md#spec-253--typdeklaration-und-registrierung) Nr. 1 b)) prüft auch der
   heutige Aufbau nicht; daran ändert diese ADR nichts.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Heutiger Aufbau: a-check, Gradle-Projektgraph, ArchUnit, Überführung, 48 Fixtures je eigener Kopie mit Gradle | Schärfste Prüfung: Namen ohne Import, Standardimporte, Implementieren und Aufrufen, Kanten aus Plugins, geschlossene Typliste der Typmodule; Bericht und Regel-IDs wie spezifiziert; Ausnahmen nach Vertrag | ≈ 10 bis 11 s je Gate-Lauf, 614 bis 644 s je Fixture-Lauf; drei Prüfer, rund 1 000 Zeilen Kotlin und fünf Regeldateien zu pflegen; die Vorgabe „Framework vor Gates“ verfehlt |
| B — a-check und ein dünnes Skript ohne Gradle für Bericht, Regel-ID, Ausnahmen, Prüfaufbau und Modulgraph; kein Bytecode; Fixtures in zwei Läufen | Hält die Berichtsform, Regel-IDs und Ausnahmen der Spezifikation ohne Spec-Änderung bis auf den Bytecode; ≈ 1 bis 2 s | Eigenbau in Bash und `awk` für JSON, JUnit XML, Ausnahmen und Graph, mit eigenen Fixtures, die ihn prüfen; dieselbe Lockerung beim Bytecode; mehr Pflege für Formen, die das Lastenheft nicht verlangt |
| C — B, dazu Bytecode allein für die Nutzung an der Grenze (`HEX-05`) und die Typliste der Typmodule | Hält `HEX-05` nach [`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis) Nr. 5 und die geschlossene Typliste für `THR-031` | Behält Gradle, Übersetzen, ArchUnit und Kotlin-Code; im heutigen Baum deklariert kein Modul außer den Port-Modulen eine Schnittstelle ([ADR-0067](0067-port-module-und-domain-modelle.md)), und die Typmodule sind Datenklassen ohne Zugriffe |
| D′ — D ohne `constructs` für JDK-Technik und Typmodule (erste Fassung dieser ADR) | Kleinste Konfiguration | Ein ausgeschriebener Name wie `java.sql.Connection` braucht keine Projektkante und bliebe im Kern unentdeckt; die Minderung von `THR-031` fiele für Zugriffe im Typmodul ganz weg |
| **D — a-check allein, Allowlists der Build-Dateien, `constructs` für JDK-Technik, zweite Rolle und Sperrliste der Typmodule, keine Ausnahmen, neunzehn Beispiele in einem Lauf (gewählt)** | Ein Prüfer, kein Gradle; ≈ 0,5 bis 1 s je Gate-Lauf, ≈ 1 s für die Beispiele; jede Form einer im Modul eingeführten verbotenen Abhängigkeit schlägt an; was fehlt, ist an a-check adressiert | Berichtsform, Regel-IDs, Ausnahmen, Bytecode und Prüfaufbau der Spezifikation entfallen für dieses Gate; die Typliste der Typmodule wird eine Sperrliste; ein Muster trifft auch Zeichenketten, und ohne Ausnahmeweg blockiert ein Fehlbefund, bis Code oder Regel geändert sind |

## Umfang der Ablösung

„Abgelöst“ heißt: die Stelle gilt nicht mehr, an ihre Stelle tritt die genannte Nummer dieser ADR. „Weiter erfüllt“
heißt: die Stelle gilt, ein anderer Träger hält sie.

[ADR-0001](0001-hexagonale-kotlin-module.md) (Accepted):

| Stelle | Ausgang |
|---|---|
| §Entscheidung „Abhängigkeiten laufen ausschließlich nach innen; Modulzyklen sind verboten“; Teilentscheidung „Rolle je Modul“ | weiter erfüllt: Kanten nach Nr. 3 a) und d), Zyklen über die Allowlists (Nr. 3 d), Beispiel 11) |
| §Konsequenzen, Folgepflicht „als Build-Regel durchgesetzt; `ARCH-NEG-01` und `ARCH-NEG-02` belegen, dass der Check anschlägt“ | abgelöst in der Form: statt einer Regel im Build eine Allowlist über die Build-Dateien im `architecture-check` (Nr. 3 d)); der Beleg ist weiter erfüllt (Beispiele 1–5 und 11) |
| Fitness Function Zeile 1, Werkzeug „Gradle-Projektgraph, Importprüfung und Bytecode-Regeln“ | abgelöst: a-check mit `tech`, `constructs` und Allowlists (Nr. 3); die Regel (`ARCH-NEG-01` wird erkannt) weiter erfüllt |
| Fitness Function Zeile 2, „ein Modul ohne Rolle in der Tabelle ist ein Fehler des Prüfaufbaus“ | abgelöst: kein Exit 2; ein neues Modul ändert die Sollform-Datei (Nr. 3 e)), ein Modul ohne Schicht bleibt ungeprüft (§Konsequenzen, Prüfaufbau) |
| Fitness Function Zeile 2, „ein Paket `adapter.driving`/`adapter.driven` außerhalb der Liste ein Befund (`HEX-01`)“ | weiter erfüllt als `construct-leak` (Nr. 3 c)), ohne die Kennung `HEX-01` im Bericht |
| Fitness Function Zeile 2, `HEX-01` bis `HEX-06` „mit den Fixtures und Nachweisen, die die Prüfmatrix von SPEC-279 Nr. 4 nennt“ | weiter erfüllt, soweit die Prüfmatrix nach der Folgepflicht Spezifikation nachzieht |
| Fitness Function Zeile 3, Werkzeug „Gradle-Projektgraph“ für Zyklus und Kante entgegen der Richtung (`ARCH-NEG-02`), Ziel `make architecture-check` | Werkzeug abgelöst (Allowlists, Nr. 3 d)); Regel und Ziel weiter erfüllt (Beispiel 11 im `architecture-check`) |
| §Verglichene Alternativen, Option E „eine verbotene Modulkante vom Modulgraph-Check erkannt“ | Begründung, keine Entscheidung; trägt weiter, die Kante erkennt die Allowlist |

[ADR-0014](0014-solid-und-architecture-fitness-functions.md) (Accepted):

| Stelle | Ausgang |
|---|---|
| §Entscheidung, Punkt „Gradle-Projektgraph“ | abgelöst durch Nr. 3 d) |
| §Entscheidung, Punkt „ArchUnit“; „Diese ADR wählt Detekt, Konsist und ArchUnit“, soweit ArchUnit | abgelöst durch Nr. 2; Detekt und Konsist gelten |
| §Entscheidung, Punkt „a-check“ | weiter erfüllt; die Rolle des Kerns regelt [ADR-0068](0068-rollen-der-schichten-und-regel-id-im-architecture-check.md) |
| §Entscheidung, Absatz „`make architecture-check` führt a-check, die Gradle-Projektgraph-Prüfung und ArchUnit aus und überführt …“ samt Berichtsform, Modul aus der Konfiguration, Regel-ID `HEX-01` bis `HEX-06`, Befund ohne Zuordnung als Werkzeugfehler, Befunde aus Gradle und ArchUnit im selben Bericht | abgelöst durch Nr. 2 |
| §Entscheidung, Absatz zum Exit-Verhalten (Exit 1 Befund, Exit 2, fehlendes Werkzeug, nicht erzeugbarer Bericht Werkzeugfehler) | weiter erfüllt (Nr. 2) |
| §Entscheidung, „`make architecture-check` ist das eine Gate für Zyklen, Importverbote und Modulgrenzen“ | weiter erfüllt: Zyklen über die Allowlists im `architecture-check`; Gradle bricht in `make test` zusätzlich ab, ist aber kein zweites Gate |
| §Entscheidung, „eine genehmigte Ausnahme nach SPEC-080 wirkt in beiden Gates“ (`architecture-check`, `module-boundary-check`) | abgelöst: beide kennen keine Ausnahme (Nr. 3 f)) |
| §Entscheidung, „Ausnahmen laufen über den Ausnahmevertrag“ | für `architecture-check` abgelöst (Nr. 3 f)), für `solid-check` weiter erfüllt; „eine Unterdrückung allein in der a-check-Konfiguration ist keine Ausnahme“ weiter erfüllt und durch Nr. 3 f) geschärft |
| §Konsequenzen, „Ein Verstoß gegen eine Regel nennt Regel-ID, Modul, Datei und verletzte Abhängigkeit“ | für `architecture-check` abgelöst: Datei, Zeile, Regelname und Import, Muster oder Block (Nr. 2) |
| §Konsequenzen, „die Lücken des Werkzeugs schließen Gradle und ArchUnit im selben Gate“; „ArchUnit Abhängigkeiten im kompilierten Ergebnis“ | abgelöst; was offen bleibt, steht in §Konsequenzen dieser ADR |
| §Konsequenzen, Negativ zum Überführungsschritt; „ausgeschriebene Namen ohne Import … dafür bleibt ArchUnit zuständig“; „Schichtregeln liegen in a-check und in ArchUnit … stabile ID“ | abgelöst durch Nr. 2 und Nr. 3 c) |
| §Konsequenzen, Folgepflicht „Eine Ausnahme ist befristet …; eine abgelaufene … blockiert das Gate“ | weiter erfüllt für `solid-check`; für `architecture-check` gegenstandslos |
| Fitness Function Zeilen „Gradle“, „ArchUnit“, „Überführung der Befunde“ | abgelöst durch Nr. 2 und 3; aus „Überführung“ gilt die Exit-Abbildung weiter |
| Fitness Function Zeile „Negativfixtures“, soweit `make architecture-check` | weiter erfüllt in der Form von Nr. 4: der vorgesehene Gate-Fehler ist die erwartete Zeile `pfad:zeile: regel` |
| Re-Evaluierungs-Trigger „eine Negativfixture … nicht mit ihrer Regel-ID im Bericht erscheint“ | für `architecture-check` abgelöst: an ihre Stelle tritt die Abweichung der Befundmenge (Nr. 4) |
| Re-Evaluierungs-Trigger „dieselbe Regel-ID … eine genehmigte Ausnahme … aus `ruleId` und `exceptionId` im Bericht“ | für `architecture-check` abgelöst (keine Ausnahme, keine Regel-ID), für `solid-check` weiter |
| Re-Evaluierungs-Trigger „a-check selbst JUnit XML und JSON ausgibt: Der Überführungsschritt entfällt“ | abgelöst: der Überführungsschritt entfällt mit dieser ADR; die Rückkehr der Berichtsform hängt an a-check-Issue #17 |

## Konsequenzen

- Positiv: `make architecture-check` erwartet ≈ 0,5 bis 1 s statt ≈ 10 bis 11 s (geschätzt aus 0,2 bis 0,4 s für
  a-check und dem Start des Containers); die Beispiele ≈ 1 s in einem Lauf statt 614 bis 644 s. Kein eigener Prüfcode
  für Regeln; eigener Code bleibt für Aufruf, Exit-Abbildung, Prüfung der zwei Schlüssel, Ablage des Berichts,
  Mengenvergleich der Beispiele und Stempel. Regelquellen sind `.a-check.yml` und die Sollform-Datei.
- Negativ (Quelle Spezifikation): Kein Bytecode. Ein ausgeschriebener Name ohne Import zu einem Modul hinter einer
  erlaubten, aber rollenwidrigen Kante, Kotlin-Standardimporte außerhalb der Sperrliste und inferierte Typen sieht
  kein Prüfer; ein Port ohne Namen aus der Aufzählung, den eine Klasse außerhalb des Hexagons implementiert oder
  aufruft, und die Schnittstelle eines Adaptermoduls neben einer anderen Kante bleiben ohne `HEX-05`
  ([`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis) Nr. 5,
  [ADR-0067](0067-port-module-und-domain-modelle.md) Nr. 7 b)). Fixtures: `BYTECODE-JDBC` geht in Beispiel 17,
  `BYTECODE-ZWEITE-ROLLE` in Beispiel 19, `TYPMODUL-JDK` in Beispiel 18; `TYPMODUL-JAVA-LANG` hält die Sperrliste in
  ausgeschriebener und Aufruf-Form, `Thread` als bloßer Typ nicht; `HEX-05-ADAPTER-SCHNITTSTELLE`,
  `HEX-05-ADAPTER-SCHNITTSTELLE-KERN`, `HEX05-GRENZE-DOMAIN`, `HEX05-GRENZE-KOMPOSITION` und die Gegenproben entfallen.
  Akzeptiert: Einen neuen öffentlichen Port sieht das `DesignReview`
  ([`SPEC-077`](../../../spec/specification.md#spec-077--solid-heuristik-und-review-record)). Trigger: ein Fall im
  Review, a-check-Issue #20 (F4) oder #19 (F10).
- Negativ (Quelle Spezifikation, Heuristik von `constructs`): Ein Muster trifft auch eine Zeichenkette (Probe b, B3 und
  B4); ohne Ausnahmeweg blockiert ein solcher Fehlbefund, bis die Zeichenkette anders geschrieben ist. Ein über Zeilen
  umbrochener Name (B5) trifft kein Muster. Akzeptiert: Ein JDK-Paketname in einer Zeichenkette außerhalb der Adapter
  ist selten, ein umbrochener Name eine absichtliche Verschleierung, die ein Review sieht. Trigger: der erste
  Fehlbefund in einer Zeichenkette, a-check-Issue #23 oder #20.
- Negativ (Sicherheit, `THR-031`,
  [`SPEC-113`](../../../spec/specification.md#spec-113--stride-risikoregister), `SEC-26` (a)): Die Sperrliste nach
  Nr. 7 ersetzt die geschlossene Typliste. Ein JDK-Typ außerhalb der Sperrliste, ein Name aus `java.lang` außer den
  gesperrten, ein gesperrter Name als bloßer Typ ohne Aufruf, ein umbrochener Name und ein inferierter Typ bleiben
  unentdeckt; ein Zoneneintrag, der ein Typmodul trifft, schaltet die Sperrliste dort ab (Beispiel 18 je Typmodul
  hält das). Grenze der Minderung, keine Akzeptanz durch diese ADR (Nr. 7): Die Typmodule sind Datenklassen nach
  [`SPEC-253`](../../../spec/specification.md#spec-253--typdeklaration-und-registrierung) Nr. 1, eine Änderung daran
  ist im Diff klein und sichtbar, und die Kanten in Adapter-, IAM- und Kernmodule bleiben voll geprüft. Trigger:
  a-check-Issue #16 (F9, Allowlist je Schicht) — dann wird die Sperrliste die geschlossene Liste; ein Fall im Review;
  eine höhere Einstufung von `THR-031`.
- Negativ (Quelle Spezifikation): Der Bericht ist Text, kein JSON und kein JUnit XML
  ([`SPEC-081`](../../../spec/specification.md#spec-081--ci-gates-und-reports)), die Regel ist der Regelname von
  a-check statt `HEX-nn` ([`SPEC-075`](../../../spec/specification.md#spec-075--architecture-rule-record),
  [`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis) Nr. 3 und 4); dieselbe Kante
  heißt je nach Schicht `app-impurity` oder `wrong-direction`, ein Befund der Allowlist `shape-unlisted` und nennt den
  ganzen Block, ein `construct-leak` nennt das Muster, nicht den Treffer. Akzeptiert: Datei, Zeile und Import machen
  die Verletzung identifizierbar. Trigger: a-check-Issue #17 (F1), #18 (F3) oder #22 (F11).
- Negativ (Quelle Spezifikation): Keine Ausnahme für `architecture-check`
  ([`SPEC-080`](../../../spec/specification.md#spec-080--architektur-ausnahmevertrag)); `ARCH-NEG-06` belegt den
  Ausnahmevertrag an `make solid-check`. Ein Fehlbefund blockiert, bis Code oder Regel geändert sind. Trigger: der
  erste Befund, der eine befristete Ausnahme bräuchte; dann a-check-Issue #13 (F2) oder eine Folge-ADR.
- Negativ: Die Ausnahmefreiheit prüft der Aufruf nur an den Schlüsseln `allow` und `markers.ignore_symbols`; ein
  `exclude`-Glob, eine erweiterte Zone oder ein Regex-Zweig nach Nr. 3 f) fällt allein im Review auf. Akzeptiert: Jede
  dieser Formen ist ein Diff an `.a-check.yml`. Trigger: ein Review findet eine solche Form, die als Regeländerung
  durchging (ein Fall); dann wird die Prüfung des Aufrufs erweitert.
- Negativ (Quelle Spezifikation): Kein Prüfaufbau. Ein Modul, das `.a-check.yml` keiner Schicht zuordnet, prüft a-check
  still nicht ([`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis) Nr. 2: „Exit 2“);
  die Sollform-Datei zwingt nur, beim Anlegen einen Diff neben `.a-check.yml` zu machen. Rollen und Port-Namen in
  `.a-check.yml` gleicht kein Lauf gegen die Spezifikation ab. Trigger: ein Fall im Review oder a-check-Issue #14 (F7).
- Negativ (Quelle Spezifikation): Kanten, die ein Plugin aus `build-logic`, die Wurzel-Build-Datei oder ein
  `apply(from = …)` einträgt, sieht die Allowlist nicht (Probe a8 der Abdeckungstabelle). Erste Abhilfe ohne neues
  Werkzeug ist eine eigene Shape für diese Dateien (Probe a2). Die Matrizen
  ([`SPEC-061`](../../../spec/specification.md#spec-061--modul-abhängigkeitsregeln)) stehen als Regex je Modul in
  `.a-check.yml`. Akzeptiert: Ein Import über eine solche Kante meldet a-check. Trigger: ein Fall im Review oder
  a-check-Issue #15 (F5).
- Negativ (Quelle Spezifikation): Eine Build-Datei, die eine Abhängigkeit über einen Alias des Versionskatalogs zieht
  (`libs.postgresql`), trägt in der Allowlist den Alias, nicht die Koordinate (Probe a7); a-check hat keinen Dialekt
  für `gradle/libs.versions.toml`. Eine Änderung dort tauscht die Abhängigkeit eines Moduls ohne Befund. Akzeptiert: Der
  Katalog ändert sich selten und sichtbar im Diff, ein neuer Alias in einer Build-Datei ändert die Allowlist. Trigger:
  ein Fall im Review oder a-check-Issue #15 (F5).
- Negativ (Quelle Spezifikation): Von den Fällen in
  [`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures) halten die neunzehn Beispiele
  `ARCH-NEG-01`, `-02`, `-08`, `-09`, `-10`, `-14` bis `-18`, `-21`, `-22` und den Teil Zugriff von `-12`;
  `ARCH-NEG-06` geht an `solid-check`. `ARCH-NEG-03`, `-04`, `-05`, `-07`, `-11`, `-19`, `-20` und der Teil Logik von
  `-12` prüfte der heutige Aufbau nicht und berührt diese ADR nicht. Fälle je Variante (weitere Technik-Klassen,
  Micrometer, Gegenproben, Prüfaufbau) entfallen.
- Negativ: Der Stempel der Beispiele hält nur über Commits ohne Änderung an den gelesenen Dateien (Nr. 5); er spart
  wenig. Ein Eingang außerhalb der Aufzählung hielte ein übernommenes `PASS`; das ist eine Frage der Hash-Funktion des
  [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md).
- Folgepflicht (Spezifikation, vor der Umsetzung): die Spezifikation folgt dieser Entscheidung —
  - [`SPEC-075`](../../../spec/specification.md#spec-075--architecture-rule-record): Regel eines Befunds von
    `architecture-check` ist der Regelname von a-check;
  - [`SPEC-076`](../../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check): Einleitung
    (Allowlists der Build-Dateien, Importe, `constructs` statt Bytecode); b) ohne den Satz zu Ausnahmen; d) Typmodule
    über Allowlist der Build-Datei und Sperrliste nach Nr. 7; der Satz zu den Regel-IDs;
  - [`LH-FA-20.a`](../../../spec/specification.md#lh-fa-20a--architecture-fitness-functions):
    „Gradle-Modulgraphstruktur“ als Allowlists der Build-Dateien;
  - [`SPEC-080`](../../../spec/specification.md#spec-080--architektur-ausnahmevertrag): gilt nicht für
    `architecture-check`, Fixture `ARCH-NEG-06` an `solid-check`;
  - [`SPEC-081`](../../../spec/specification.md#spec-081--ci-gates-und-reports): Bericht von `architecture-check` ist
    die Textausgabe;
  - [`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures): die neunzehn Beispiele nach
    Nr. 4 in einem Lauf, Vergleich der Menge, `ARCH-NEG-06` an `solid-check`, statt „Testprojekt, das nur die genannte
    Kante einführt“ und „mit Regel-ID“;
  - [`SPEC-065`](../../../spec/specification.md#spec-065--publikations--und-bom-gates): `module-boundary-check` ist der
    Teil von `architecture-check` mit den Allowlists der Build-Dateien, ohne Ausnahmevertrag, Bericht als Text;
  - [`SPEC-066`](../../../spec/specification.md#spec-066--negative-publikationsfixtures): P-03 und P-04 sind die
    Beispiele 11 und 1–4;
  - [`SPEC-111`](../../../spec/specification.md#spec-111--solid-regelmatrix): `SOLID-DIP-01` ohne Bytecode und
    Gradle-Graph; `SOLID-EXC-01` mit Gate `solid-check`; `SOLID-OCP-01` hält `architecture-check` nur, soweit eine
    Regel nach Nr. 3 es trägt, sonst das Review; Berichtsform ohne `architecture-check`;
  - [`SPEC-253`](../../../spec/specification.md#spec-253--typdeklaration-und-registrierung) Nr. 1 a) und b): die
    Abhängigkeitsregel über die Allowlist der Build-Datei, Zugriffe über die Sperrliste nach Nr. 7;
  - [`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis) Nr. 2 (Modul ohne Rolle),
    Nr. 3 (`HEX-01` „in Build-Dateien und Quelltext“ statt „auf Gradle-Ebene und im Bytecode“; die HEX-Regeln als
    Regeln, nicht als Kennungen im Bericht), Nr. 4 (Prüfung und Bericht: a-check, Fixtures nach Nr. 4) und Nr. 5
    (Nutzung an der Grenze und Schnittstelle eines Adaptermoduls hält das Review, das Gate den Namen nach Nr. 1; die
    Kante aus dem Kern in ein Typmodul ohne Kennung `HEX-05`);
  - [`SPEC-057`](../../../spec/specification.md#spec-057--security-testkatalog-und-erwartete-orakel) `SEC-26` (a):
    Orakel „`architecture-check` endet mit Exit 1 und einer Befundzeile in der Datei des Typmoduls“ statt „meldet
    `ARCH-NEG-12`“;
  - [`SPEC-113`](../../../spec/specification.md#spec-113--stride-risikoregister) `THR-031`, Anm. 2: die Typmodul-Regel
    hält Kanten voll, Zugriffe als Sperrliste im Quelltext, mit der Grenze aus §Konsequenzen;
  - [`SPEC-280`](../../../spec/specification.md#spec-280--rückverfolgbarkeit-lastenheft--spezifikation): die
    Nachweis-Spalte folgt `SPEC-082` — bei
    [`LH-QA-19`](../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung)
    `ARCH-NEG-06` über `make solid-check`; bei
    [`LH-QA-04`](../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung)
    „Bericht des Gates mit `ruleId`“ als Befundzeile; bei
    [`LH-QA-15`](../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene) und
    [`LH-FA-20`](../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln) die Fälle, die
    `SPEC-082` danach führt. Die Zeilen von
    [`LH-FA-01`](../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) (`ARCH-NEG-12`) und
    [`LH-RB-03`](../../../spec/lastenheft.md#lh-rb-03--telemetrie-über-otlp) (`ARCH-NEG-08`) bleiben.

  [`SPEC-022`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge),
  [`SPEC-061`](../../../spec/specification.md#spec-061--modul-abhängigkeitsregeln) (Fail-Fixtures `ARCH-NEG-01`, `-02`,
  `-09`, `-10` bleiben als Beispiele) und
  [`SPEC-121`](../../../spec/specification.md#spec-121--geschlossene-mengen-und-ergebnisstatus) Nr. 4
  (Docker-Startfehler als Auslöser von Exit 2) bleiben im Wortlaut.
- Folgepflicht (Lastenheft, Draft): nach Nr. 6 keine, wenn die Annahme die Lesart bestätigt; sonst geht eine eigene,
  reviewte Änderung am Lastenheft der Annahme voraus, oder diese ADR zieht nach.
- Folgepflicht ([ADR-0068](0068-rollen-der-schichten-und-regel-id-im-architecture-check.md), Proposed, vor ihrer
  Annahme): Nr. 1 bleibt; Nr. 2 bleibt für die Kanten, aber „Kanten, die allein die Matrizen oder SPEC-076 d) bis g)
  verbieten, prüft der Modulgraph“ heißt „prüfen die Allowlists der Build-Dateien“; Nr. 3 und 4 (Regel-ID aus den
  Rollen, Menge der bekannten Regelnamen) entfallen mit der Überführung, ebenso die Ableitung `HEX-05` für Kern →
  Typmodul und der Ausgang des Trigger-Audits zu „Befund ohne Zuordnung“; in §Konsequenzen „Modulgraph und Bytecode
  melden die Kante weiter“, „trägt allein der Modulgraph“ und der Befund ohne HEX-Rolle (Exit 2) auf die Allowlists
  bzw. entfallen; Option J und die Fitness Function: `ARCH-NEG-09`, `-14` bis `-16` als Beispiele 6 bis 9 mit dem
  Regelnamen, `ARCH-NEG-09-typmodul`, `TYPMODUL-ALS-ZIEL` und `A-CHECK-KONFIGURATION` entfallen; die Trigger, die
  `rollen.txt` und `kanten.txt` messen, zeigen auf `.a-check.yml`.
- Folgepflicht ([ADR-0067](0067-port-module-und-domain-modelle.md), Proposed, vor ihrer Annahme): Nr. 7 b) bleibt
  Begriffsbestimmung und ist keine Prüfung des Gates; Option E der Erkennung („braucht den Bytecode“) und die Zeile
  „Hexagon-Regeln je Modul“ der Fitness Function: Nr. 7 a) über `constructs`, Nr. 7 b) im Review, `ARCH-NEG-17` mit
  einem Fall (Beispiel 10); die zwei Zeilen „Gradle-Projektgraph“: Allowlists der Build-Dateien und Kanten der
  Schichten, `ARCH-NEG-21` und `-22` als Beispiele 15 und 16 mit dem Regelnamen statt `SPEC-076.g` und `HEX-04`; die
  Folgepflicht zu diesen Regel-IDs und die Fälle nach Nr. 7 b) entfallen; die Akzeptanz „die der Modulgraph meldet“
  heißt „die die Allowlist meldet“.
- Folgepflicht ([ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md); hier nicht geändert, blockiert diese ADR
  nicht): Die Stempel
  der Beispiele werden nach 0070 gebildet, mit dem Eingang nach Nr. 5; ist 0070 bei der Umsetzung nicht `Accepted`,
  läuft der Satz ungestempelt in jedem `make gates`. Gegenlauf, Stichprobe und Release-Verhalten — die erste Fassung
  dieser ADR schlug eine rotierende Stichprobe k = 3 je `make gates` und keinen Volllauf vor — entscheidet 0070 für
  alle Einheiten, gegen [`SPEC-065`](../../../spec/specification.md#spec-065--publikations--und-bom-gates) („nur grün,
  wenn der Check tatsächlich ausgeführt wurde“). Liegen beide ADRs auf `main`, wird die Nennung „Entwurf 0070“ hier ein
  Link (Referenz-Nachzug).
- Folgepflicht (Code und Harness, die Umsetzung): `tools/repo/architecture-check.sh` ohne Gradle nach Nr. 2 und 3 f);
  das Skript der Beispiele fährt den einen Lauf und die Schlüsselprobe nach Nr. 4; `.a-check.yml` mit `constructs`
  nach Nr. 3 c) und 7 und `shapes` nach Nr. 3 d) und e), die Sollform-Datei neben dem Aufrufskript; Task, Plugin
  `openiam.architecture`, Kotlin-Code, ArchUnit-Pin, die fünf Regeldateien und die 48 Fixtures entfernt;
  `harness/sensors/architecture-check.md` nennt die akzeptierten Negative als Grenzen, und die Zeile in
  `harness/README.md` §Sensors nennt diese ADR. Bei der Einführung je einmal geprobt: Sollform-Datei mit einem neuen
  Modul (`shape-differs`), Zyklus zweier Projekte unter `make test` (Verhalten von Gradle, kein Gate).
- Folgepflicht (Security Owner, nach der Umsetzung, getrennt von dieser ADR): `residualRisk` und `status` von
  `THR-031` nach SPEC-039 neu bewerten; bleibt der Rest hoch, ein `RiskAcceptance`-Record nach SPEC-056 mit
  `threatId` `THR-031`, sonst blockiert die Freigabeschwelle (SPEC-202 Nr. 5).
- Folgepflicht (bei Annahme): Der ADR-Index vermerkt bei [ADR-0001](0001-hexagonale-kotlin-module.md) und
  [ADR-0014](0014-solid-und-architecture-fitness-functions.md) die Teilablösung durch diese ADR.
- Folgepflicht (an a-check, Issues angelegt), nach Priorität, gemessen am Lastenheft, mit der Entscheidung, die daran
  hängt: **P1** #14 (F7, Abdeckung als Befund; ein Modul ohne Schicht wird Exit 2), #15 (F5, Kanten aus Build-Dateien,
  [`LH-QA-04`](../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung);
  ersetzt die Regex je Modul, nennt die Kante statt des Blocks, sieht Plugins und Katalog), #16 (F9, Allowlist je
  Schicht; macht die Sperrliste der Typmodule zur geschlossenen Liste für `THR-031`). **P2** #19 Teil 1 (F10,
  „implementiert“;
  [`LH-QA-04`](../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung)
  verlangt, dass Driven Adapter Outbound Ports implementieren; hebt drei der vier `HEX-05`-Negative), #20 (F4, Namen
  ohne Import; hebt die Namen hinter erlaubten Kanten und den umbrochenen Namen), #21 (F6, Zyklen,
  [`LH-QA-19`](../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung); heute
  tragen sie die Allowlists), #23 (Zeichenketten in `constructs`; nimmt den Fehlbefund ohne Ausnahmeweg). **P3** #22
  (F11, Symbol im `construct-leak`), #24 (F8, Globs mit `**` in der Mitte; `constructs` trägt den Fall), #19 Teil 2
  („ruft auf“, inferierte Typen; stößt an die Textheuristik von a-check). **Für dieses Gate nicht benötigt**, weil das
  Lastenheft es nicht verlangt: #13 (F2, Ausnahmen; das Gate hat keine), #17 (F1, JSON/JUnit) und #18 (F3, Regel-ID je
  Kante).

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| a-check über den Arbeitsbaum | Grün auf dem Baum; kein Gradle-Aufruf im Gate | `make architecture-check` |
| Aufruf von a-check | `allow` auf oberster Ebene oder `markers.ignore_symbols` in `.a-check.yml` ergibt Exit 2 vor dem Start von a-check; belegt durch die Schlüsselprobe im Lauf der Beispiele | `make architecture-check`, `make architecture-fixtures` |
| `shapes` auf `settings.gradle.kts` gegen die Sollform-Datei | Ein neues Modul ohne Änderung der Sollform-Datei ergibt `shape-differs` (Probe bei der Einführung) | `make architecture-check` |
| Negative Beispiele, ein Lauf | Die Befundmenge gleicht der erwarteten Menge `pfad:zeile: regel` der neunzehn Beispiele. Rot machen ihn etwa: `org.springframework` aus `tech` entfernt, eine Kante vom Kern zu einer Adapterschicht in `edges` erlaubt, `blf-engine` in die Allowlist von `blf-api` aufgenommen, das Muster `java.io` aus der Sperrliste der Typmodule entfernt | `make architecture-fixtures` |
| Stempel der Beispiele | Ein geändertes Byte in jedem Eingang aus Nr. 5 ändert den Hash; eine Änderung an Dateien, die a-check im Lauf nicht liest (Doku, Tests, `build-logic/`), ändert ihn nicht | Stempel-Prüfung nach [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- a-check eines der Issues #13, #14, #15, #16, #17, #18, #19, #20 oder #23 liefert (Messgröße: Release-Notes beim
  Wechsel des Pins); dann kehrt die zugehörige Form der Spezifikation über a-check zurück, bei #16 wird die Sperrliste
  der Typmodule eine geschlossene Liste;
- ein Befund eine befristete Ausnahme bräuchte, auch ein Fehlbefund in einer Zeichenkette (Messgröße: ein Fall);
- ein Review eine Verletzung findet, die eine akzeptierte Lücke durchlässt — Name ohne Import hinter einer erlaubten
  Kante, umbrochener Name, nicht gesperrter Zugriff in einem Typmodul, Port an der Nutzung an der Grenze, Kante aus
  einem Plugin oder dem Versionskatalog, Modul ohne Schicht, Ausnahme als Regeländerung nach Nr. 3 f) (Messgröße: ein
  Fall);
- `THR-031` höher als Hoch eingestuft wird oder `SEC-26` (a) eine Form braucht, die die Sperrliste nicht kennt
  (Messgröße: eine Änderung an [`SPEC-113`](../../../spec/specification.md#spec-113--stride-risikoregister) oder
  [`SPEC-057`](../../../spec/specification.md#spec-057--security-testkatalog-und-erwartete-orakel));
- eine Änderung am Lastenheft eine Messmethode aus Nr. 6 strenger fasst (Messgröße: eine Änderung an
  [`LH-QA-04`](../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
  [`LH-QA-15`](../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
  [`LH-QA-19`](../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung) oder
  [`LH-FA-20`](../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln));
- `make architecture-check` länger als 3 s braucht (Messgröße: Wandzeit auf dem Rechner der Messung oben).

## Durchsicht

Design-Review der ersten Fassung vom 2026-12-01 (3 HIGH, 9 MEDIUM, 3 LOW, 4 INFO), je Befund der Ausgang:

| Befund | Ausgang |
|---|---|
| H-1 Name ohne Import, widerlegte Prämisse | eingearbeitet: `constructs` je JDK-Paket aus `tech` (Nr. 3 c)), Beispiel 17, Grenzen Zeichenkette und Umbruch als Negativ; Nr. 6 nennt, was die Messmethode von [`LH-QA-04`](../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung) hält und was nicht |
| H-2 `THR-031` ohne Ausgang | eingearbeitet: Nr. 7, gemindert mit Grenze über die Sperrliste, Beispiel 18, Restrisiko als Negativ mit Trigger #16, `SEC-26` und `SPEC-113` in Folgepflicht (Annahme des Rests: N-1) |
| H-3 Supersedes zu eng | eingearbeitet: §Umfang der Ablösung je Stelle beider ADRs |
| M-1 `Schärft:` und Folgepflicht unvollständig | eingearbeitet: SPEC-057, -061, -065, -066, -113, -121, -253, -280 und die Verfeinerung von [`LH-FA-20`](../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln) ergänzt; `ARCH-NEG-06` an `solid-check` statt Wegfall |
| M-2 `ARCH-NEG-18`, `-21`, `-22` ohne Ausgang | eingearbeitet: Beispiele 14 bis 16, dazu `ARCH-NEG-08` (13) und `ARCH-NEG-10` (12); je eine Datei im selben Lauf |
| M-3 Folgepflichten an 0067/0068 | eingearbeitet: je Stelle genannt |
| M-4 `mode: exact` | eingearbeitet: Sollform-Datei, `shape-differs`, zweite Regelquelle, im Eingang des Stempels, Probe bei Einführung |
| M-5 Projektquellen als Eingang | eingearbeitet: die gelesenen Dateien des Baums gehören zum Eingang; der Stempel spart darum wenig |
| M-6 Unterdrückungswege | eingearbeitet: Bestimmung „Ausnahme“ in Nr. 3 f), Review für `exclude`, Zonen, Regex als Negativ mit Trigger; Schlüsselprobe im Lauf der Beispiele |
| M-7 Versionskatalog | eingearbeitet: akzeptiertes Negativ mit Trigger #15 |
| M-8 Gegenlauf über den Gegenstand hinaus | eingearbeitet: Optionen E bis G und die Stichprobe an den Entwurf 0070 übergeben; diese ADR legt nur den Eingang ihrer Einheit fest |
| M-9 Vorrang des Lastenhefts | eingearbeitet: Nr. 6 macht die Lesart zum Teil der Annahme; strengere Lesart hält die Annahme auf |
| L-1 Abwärtsverweis auf Welle und Slices | eingearbeitet: aus §Geschichte entfernt |
| L-2 „Kein eigener Prüfcode“ | eingearbeitet: „kein eigener Prüfcode für Regeln“, eigener Code und zwei Regelquellen genannt |
| L-3 Wiedergabe des Lastenhefts | eingearbeitet: Connector-Fall und Kubernetes im Kontext |
| INFO-1 Gradle bei Zyklen | eingearbeitet: Zyklen hält die Allowlist (Beispiel 11), Gradle nur zusätzlich, Probe bei Einführung |
| INFO-2 Index-Vermerk | eingearbeitet: Folgepflicht bei Annahme |
| INFO-3 `constructs` nicht abgewogen | eingearbeitet: Option D′ |
| N-1 (Abgleich) Restrisiko per ADR-Annahme | eingearbeitet: Nr. 7 „gemindert mit Grenze“ nach SPEC-039; ein hoher Rest geht in einen `RiskAcceptance`-Record nach SPEC-056, Folgepflicht an den Security Owner; die ADR-Annahme ist keine Akzeptanz |
| Hinweis (Abgleich) Zone als Teilstring | eingearbeitet: Zone als Liste der übrigen Pfade, Nachzug je neuer Schicht, Beispiel 18 je Typmodul |
| INFO-4 Carveout nicht genannt | zurückgewiesen: eine ADR verweist nicht auf einen Carveout (Referenz-Richtung); den Bezug hält die Umsetzung |

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-01 | Proposed. Anlass: Auftrag des Operators der Maschinengruppe, mit a-check auszukommen, und die Abdeckungstabelle zu a-check `v0.24.0`. Architect-Lauf auf w1 | [`belege/0014/a-check-abdeckung/`](belege/0014/a-check-abdeckung/README.md) |
| 2026-12-01 | Fassung nach der Durchsicht, weiter Proposed: `constructs` für JDK-Technik, zweite Rolle und Sperrliste der Typmodule; Ausgang für `THR-031`; §Umfang der Ablösung; neunzehn Beispiele; Stempel-Eingang mit gelesenem Baum; Gegenlauf an den Entwurf 0070; Lesart des Lastenhefts als Teil der Annahme; Issue-Nummern von a-check. Architect-Lauf in getrenntem Kontext, je Befund §Durchsicht | Review-Report vom 2026-12-01 auf dem Zweig `review-0069` — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
| 2026-12-01 | Nachzug aus dem Abgleich der Fassung, weiter Proposed: N-1 — `THR-031` gemindert mit Grenze nach SPEC-039, ein hoher Rest per `RiskAcceptance` nach SPEC-056 statt per ADR-Annahme; Zone der Sperrliste als Liste, Beispiel 18 je Typmodul | Abgleich vom 2026-12-01 auf dem Zweig `review-0069` — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
| 2026-12-01 | Priorität der a-check-Issues nach dem Lastenheft statt nach der Spezifikation: P1 #14, #15, #16; P2 #19, #20, #21, #23; P3 #22, #24; für dieses Gate nicht benötigt #13, #17, #18 | — |
| 2026-12-01 | Accepted. Die Lesart des Lastenhefts nach Nr. 6 trägt die Freigabe des Operators der Maschinengruppe, offene Fragen nach den Empfehlungen der Maschinen zu entscheiden; Abgleich des Reviews ohne offenen Befund | — |
| 2026-12-01 | Referenz-Nachzug ohne Änderung der Entscheidung: „Entwurf 0070“ als Link auf [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) nach deren Annahme, wie §Konsequenzen ihn vorsieht | — |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
