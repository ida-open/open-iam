# ADR-0009: Zentraler Business Logic Catalog

**Status:** Accepted

**Datum:** 2026-12-02

**Autor:** Architekturentwurf

**Bezug:**
[`LH-FA-12`](../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik),
[`LH-QA-11`](../../../spec/lastenheft.md#lh-qa-11--zentralität-und-regeltransparenz),
[`LH-FA-09`](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
[`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen),
[`LH-QA-01`](../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik),
[ADR-0003](0003-deklarative-ausdruckssprache.md)

**Schärft:** [`ARC-019`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-023`](../../../spec/architecture.md#1-komponenten-übersicht),
[`LH-FA-12.a`](../../../spec/specification.md#lh-fa-12a--autoritativer-business-logic-catalog),
[`SPEC-027`](../../../spec/specification.md#spec-027--regelpaket),
[`SPEC-029`](../../../spec/specification.md#spec-029--decision-trace),
[`SPEC-030`](../../../spec/specification.md#4-fehler-codes-und-logging-felder),
[`SPEC-035`](../../../spec/specification.md#spec-035--geschäftslogik-verbot-in-adaptern),
[`SPEC-038`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge),
[`SPEC-186`](../../../spec/specification.md#spec-186--geschlossene-mengen-der-regelsprache-und-der-prozessdefinition),
[`SPEC-041`](../../../spec/specification.md#spec-041--regelpaket-freigabenachweis),
[`SPEC-123`](../../../spec/specification.md#spec-123--audit-ereignis),
[`SPEC-456`](../../../spec/specification.md#spec-456--eingaben-und-ergebnisse-der-laufzeit-decision-trace)

## Kontext

[`LH-FA-12`](../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik)
verlangt einen logisch zentralen, versionierten und deklarativen Regelkatalog als einzige Quelle kundenspezifischer
Entscheidungen, [`LH-QA-11`](../../../spec/lastenheft.md#lh-qa-11--zentralität-und-regeltransparenz) die
Rückführbarkeit jeder Entscheidung auf eine veröffentlichte Regeldefinition und Version sowie Validierung und
Simulation vor der Aktivierung. „Zentral“ bezeichnet die autoritative Definition und Veröffentlichung, nicht einen
verpflichtenden Netzwerkdienst; eine laufende Auswertung bleibt an den bei ihrem Start fixierten Snapshot gebunden
([`LH-FA-12`](../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik),
Boundary). Jede Komposition muss dieselben Entscheidungen treffen
([`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen)),
und der Kern darf keinen Netzwerkdienst voraussetzen
([`LH-FA-09`](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework));
der Katalog definiert und veröffentlicht deshalb zentral, die Auswertung muss aber dort laufen können, wo die Mutation
stattfindet ([`ARC-019`](../../../spec/architecture.md#1-komponenten-übersicht): Ports und Snapshots, kein
verpflichtender zentraler Remote-Service). Fachliche Regeln bleiben nach
[`LH-FA-12`](../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik)
deklarativ und zentral katalogisiert.

## Entscheidung

Wir wählen **einen logisch zentralen, versionierten Katalog mit unveränderlichen Regelpaket-Snapshots, die eine
gemeinsame Engine lokal auswertet**.

Der Katalog ist die einzige autoritative Quelle kundenspezifischer Entscheidungen. Ein Entwurf wird typgeprüft, auf
Zyklen und unerlaubte Operationen geprüft und als unveränderliche Paketversion atomar veröffentlicht
([`LH-FA-12.a`](../../../spec/specification.md#lh-fa-12a--autoritativer-business-logic-catalog),
[`SPEC-027`](../../../spec/specification.md#spec-027--regelpaket)). Jede Auswertung pinnt genau eine veröffentlichte
Version; fehlt sie lokal, bricht die Mutation mit `RULE_SNAPSHOT_UNAVAILABLE` ab, und es gibt keinen stillen Wechsel auf
die neueste Version ([`SPEC-030`](../../../spec/specification.md#4-fehler-codes-und-logging-felder)). Jede
Komposition wertet denselben Snapshot lokal mit derselben Engine aus; ein
zentraler Remote-Regeldienst ist keine Voraussetzung. Entscheidungen tragen `rulePackageVersion` und `decisionId`
([`SPEC-029`](../../../spec/specification.md#spec-029--decision-trace)), Simulation ist read-only. Adapter und
Connectoren setzen Entscheidungen um und treffen keine
([`SPEC-035`](../../../spec/specification.md#spec-035--geschäftslogik-verbot-in-adaptern)). Freigabe und
Integritätsnachweis der Pakete regelt
[`SPEC-041`](../../../spec/specification.md#spec-041--regelpaket-freigabenachweis), die Ausdruckssprache der Regeln
[`SPEC-186`](../../../spec/specification.md#spec-186--geschlossene-mengen-der-regelsprache-und-der-prozessdefinition).

**Nachvollziehbarkeit im Audit.** Das Audit-Ereignis einer Änderung nennt jeden Stand, dessen Regeln für sie
ausgewertet wurden, mit Version, `decisionId` und den Regeln, die das Ergebnis bestimmt haben, auch Validierungen und
das Berechtigungsmodell; eine von einer Validierung abgewiesene Änderung erzeugt ein eigenes Ereignis
([`SPEC-123`](../../../spec/specification.md#spec-123--audit-ereignis)). Erklärungstexte und Codes stehen
unveränderlich im Stand, Werte hält das Audit nicht.

**Auswerten ohne Aussage über Verborgenes.** `validate` und `evaluate` setzen voraus, dass der Aufrufer alles lesen
darf, was die ausgewerteten Regeln lesen, sonst `ACCESS_DENIED`
([`SPEC-456`](../../../spec/specification.md#spec-456--eingaben-und-ergebnisse-der-laufzeit-decision-trace) Nr. 6).
Verworfen sind das Auslassen allein der betroffenen Regeln (ein Teilergebnis, das wie ein vollständiges aussieht) und
die Auswertung mit unbestimmten Werten (eine Abweisung, deren Ausbleiben wieder auf den Wert schließen lässt). Preis:
Wer nicht alles lesen darf, kann solche Regeln nicht vorab prüfen.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Regeln dezentral in den Services und Connectoren | Teams ändern Regeln im eigenen Release-Rhythmus; weder Snapshot-Verteilung noch zentrale Governance sind nötig | [`LH-FA-12`](../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik) schließt kundenspezifische Entscheidungen in Connectoren und Adaptern aus; Abhängigkeitsanalyse, Simulation und Erklärung über Servicegrenzen hinweg wären nicht möglich, und eine Entscheidung ließe sich nicht auf eine veröffentlichte Regelversion zurückführen ([`LH-QA-11`](../../../spec/lastenheft.md#lh-qa-11--zentralität-und-regeltransparenz)) |
| B — Regeln im Code oder im Deployment der Anwendung (Kotlin-Regelcode, Konfigurationsdateien im Release) | Der Compiler und das Code-Review prüfen die Regeln; kein Katalog mit eigenem Publish-Prozess | Jede Regeländerung braucht Build und Deployment, obwohl Kundenadministratoren Regeln ohne Anwendungsprogrammierung über die Metadaten-API pflegen sollen ([Stakeholder](../../../spec/lastenheft.md#2-stakeholder)); Regeln als Kotlin-Code wären kundenseitig ausführbarer Code, den [`LH-QA-01`](../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik) ausschließt, und eine Simulation vor der Aktivierung ([`LH-QA-11`](../../../spec/lastenheft.md#lh-qa-11--zentralität-und-regeltransparenz)) hätte keinen eigenen Aktivierungsschritt, an dem sie ansetzt |
| C — Externe Registry, die Regeln zur Auswertungszeit abruft, ohne Snapshot-Pinning | Eine Änderung wirkt sofort bei allen Auswertern; es gibt keinen lokalen Snapshot-Bestand und keine Verteilung | Eine laufende Auswertung könnte die Regelversion wechseln, was die Boundary von [`LH-FA-12`](../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik) ausschließt; die Erreichbarkeit der Registry würde zur Bedingung jeder Auswertung, und das Framework bräuchte einen Netzwerkdienst ([`LH-FA-09`](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)); ohne gepinnte Version ließe sich eine Entscheidung nicht reproduzieren |
| **D — Zentraler Katalog mit lokalen Snapshots** | Eine autoritative Definition, aber lokale Auswertung: dieselbe Regelversion bleibt in jeder Komposition reproduzierbar, die Auswertung hängt nicht an der Erreichbarkeit des Katalogs, und Simulation und Abhängigkeitsanalyse laufen auf Paketebene, ohne produktive Daten zu ändern | Snapshots müssen jeden Auswerter erreichen, und ein Auswerter ohne den gepinnten Snapshot lehnt die Mutation ab, statt eine andere Version zu nehmen; mehrere Paketversionen koexistieren, solange Auswertungen sie gepinnt haben, und Regelabhängigkeiten sowie die Freigabe machen Änderungen aufwendiger als eine lokale Anpassung |

Zur Nachvollziehbarkeit im Audit:

| Option | Pro | Contra |
|---|---|---|
| **A — Ausgewertete Stände und bestimmende Regeln am Ereignis der Änderung (gewählt)** | Jede Entscheidung ist auf Definition und Version zurückführbar; keine Werte und kein zweiter Bestand | Die Ereignisse wachsen mit der Zahl der Pakete; jede Abweisung einer Validierung schreibt ein Ereignis am Kettenkopf; wer die Erklärung braucht, muss die Paketdatei des Stands haben |
| B — Allein den Stand, dessen Regel die Änderung bewirkt hat | Kleine Ereignisse | Eine durch Validierungen zugelassene Änderung wäre keinem Stand zuzuordnen ([`LH-QA-11`](../../../spec/lastenheft.md#lh-qa-11--zentralität-und-regeltransparenz)) |
| C — Den vollständigen Decision Trace als eigenen Bestand speichern | Erklärung unmittelbar abrufbar | Zweiter Bestand mit Port, Aufbewahrung und Zugriffsschutz; Eingabewerte wären Personendaten außerhalb der Löschung des Objekts |

## Konsequenzen

- Positiv: Jede Entscheidung ist über `rulePackageVersion` und `decisionId` auf Regeldefinition und Version
  zurückführbar; die Wirkung einer Regeländerung zeigen Abhängigkeitsgraph und Simulation vor der Aktivierung.
- Positiv: Der Katalog ist keine Laufzeitabhängigkeit der Auswertung: Das Framework lädt freigegebene Snapshots
  lokal, ohne Netzwerkdienst.
- Negativ: Was die Positivlisten
  ([`SPEC-121`](../../../spec/specification.md#spec-121--geschlossene-mengen-und-ergebnisstatus)) nicht ausdrücken, darf
  auch kein Connector ersatzweise entscheiden; eine Fachanforderung außerhalb des Ausdrucksumfangs verlangt eine
  Erweiterung der Engine mit Review und Threat-Model-Neubewertung ([ADR-0003](./0003-deklarative-ausdruckssprache.md)).
- Negativ: Die Kontrolle gegen Geschäftslogik in Adaptern ist nur zum Teil automatisierbar; Import- und
  Architekturprüfung werden durch fachliche Code-Reviews ergänzt
  ([`SPEC-035`](../../../spec/specification.md#spec-035--geschäftslogik-verbot-in-adaptern)).
- Negativ: Eine kundenspezifische Entscheidung im Connector (`ARCH-NEG-07`, `HEX-06`) weist `architecture-check` nicht
  ab. a-check drückt eine Entscheidung im Code nicht aus, deshalb gibt es kein Beispiel; die Grenze steht in der
  Sensor-Beschreibung von `architecture-check`, der Ausgang folgt
  [ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md)
  Nr. 3. Akzeptiert: Die Spezifikation trägt den Review-Anteil selbst
  ([`SPEC-035`](../../../spec/specification.md#spec-035--geschäftslogik-verbot-in-adaptern)), die Importprüfung hält
  die Abhängigkeiten, und die Entscheidung im Connector fällt im Code-Review auf, das jede Änderung eines Connectors
  durchläuft. Träger: Der Reviewer-Skill (`.harness/skills/reviewer.md`) führt die Regel als Zeile. Trigger: ein
  Verstoß, den das Review übersehen hat (Messgröße: ein Fall).
- Negativ: Eine Veröffentlichung wirkt nur für neue Auswertungen; laufende behalten ihre Version, und fehlt ein Snapshot
  lokal, entsteht ein Fehler statt eines Ersatzergebnisses.
- Folgepflicht: Die Erklärung einer Entscheidung enthält keine geheimen Attribute
  ([`LH-FA-12.a`](../../../spec/specification.md#lh-fa-12a--autoritativer-business-logic-catalog),
  [`SPEC-029`](../../../spec/specification.md#spec-029--decision-trace)).

**Hingenommene Bedrohungen und Folgen.** Die Grenze ist die genannte Komponente aus `Schärft:`.

| Bedrohung bzw. Folge | Grenze | Warum tragbar | Erneut prüfen, wenn |
|---|---|---|---|
| Eine Abweisung von `validate` bzw. `evaluate` zeigt, dass eine ausgewertete Regel etwas liest, das der Aufrufer nicht lesen darf, bei einem Pfad auch, dass er zu einem solchen Objekt führt; ein ändernder Aufruf bestätigt über `VALIDATION_RULE_REJECTED`, ob eine Validierung zutrifft (`THR-048`) | `ARC-019` | Die verworfenen Wege (Teilergebnis, unbestimmte Werte) verraten mehr oder täuschen über das Ergebnis; der ändernde Aufruf verlangt die Schreiberlaubnis, und die Abweisung steht im Audit | sich über solche Abweisungen ein geschützter Wert bestimmen lässt (Messgröße: ein Fall) |

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Regelpaket-Prüfung | Typsicherheit, Zyklusfreiheit, erlaubte Operationen, unveränderliche Snapshots und Simulation ohne Persistenz ([`SPEC-038`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge)) | `make rule-package-check` |
| E2E | `E2E-008`: Ein Snapshot-Wechsel während einer Auswertung lässt den laufenden Request an die alte Version gebunden ([`SPEC-085`](../../../spec/specification.md#spec-085--verbindlicher-framework-e2e-katalog)) | `make e2e-embedded`, `make e2e-distributed` |
| Regelpaket-E2E | `REG-E2E-013`: Das Audit nennt je Änderung und je Abweisung jeden ausgewerteten Stand ([`SPEC-466`](../../../spec/specification.md#spec-466--regeln-regelpaket-und-ereignisse-im-nachweis)) | `make e2e-embedded`, `make e2e-distributed` |
| E2E | `E2E-002`: Eine Attributänderung führt zu deterministischer Neuberechnung und einem Decision Trace ([`SPEC-085`](../../../spec/specification.md#spec-085--verbindlicher-framework-e2e-katalog)) | `make e2e-embedded`, `make e2e-distributed` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn `E2E-008`
([`SPEC-085`](../../../spec/specification.md#spec-085--verbindlicher-framework-e2e-katalog)) meldet, dass ein laufender
Request nach einem Snapshot-Wechsel nicht an die Version bei seinem Start gebunden blieb, oder wenn die Festlegung der
Positivlisten für Step-Typen, Ausdrucksfunktionen, Regeloperatoren und Paketoperationen
([`SPEC-186`](../../../spec/specification.md#spec-186--geschlossene-mengen-der-regelsprache-und-der-prozessdefinition))
eine fachliche Anforderung zeigt, die sich im Katalog nicht ausdrücken lässt und deshalb in einem Adapter entschieden
würde. Ebenso, wenn eine
kundenspezifische Entscheidung in einem Connector ein Verstoß ist, den das Review übersehen hat (Messgröße: ein Fall;
siehe Konsequenzen), oder wenn eine
Bedingung der Spalte „Erneut prüfen, wenn“ unter den hingenommenen Bedrohungen und Folgen eintritt.

Zur Nachvollziehbarkeit im Audit: erneut prüfen, wenn das Audit-Ereignis einer Änderung oder Abweisung einen
ausgewerteten Stand nicht nennt (Messgröße: ein Fall, etwa in `REG-E2E-013`), oder wenn das Lastenheft die Erklärung
einer Entscheidung ohne die Paketdatei ihres Stands verlangt.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-20 | Proposed | — |
| 2026-12-02 | Nachzug nach Durchsicht, weiter Proposed: Zeile `ARCH-NEG-07` der Fitness Function als Review nach [ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 3, weil a-check eine Entscheidung im Connector nicht ausdrückt; Re-Evaluierungs-Trigger für die Teilentscheidung zum Audit | Review-Report [`2026-12-02-adr-annahme-wave-002.md`](../../reviews/2026-12-02-adr-annahme-wave-002.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
| 2026-12-02 | Überarbeitet nach Durchsicht, weiter Proposed: `ARCH-NEG-07` als akzeptiertes Negativ mit Warum, Trigger und Träger im Reviewer-Skill statt einer Review-Zeile in der Fitness Function | Review-Report [`2026-12-02-adr-0073.md`](../../reviews/2026-12-02-adr-0073.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
| 2026-12-03 | Accepted nach Freigabe des Operators | — |
