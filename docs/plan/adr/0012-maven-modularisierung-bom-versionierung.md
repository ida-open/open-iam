# ADR-0012: Maven-Modularisierung, BOM und Versionierung

**Status:** Accepted

**Datum:** 2026-11-29

**Autor:** Architekturentwurf

**Bezug:**
[`LH-FA-09`](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
[`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen),
[`LH-FA-16`](../../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom),
[`LH-FA-17`](../../../spec/lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases),
[`LH-QA-15`](../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
[`LH-QA-16`](../../../spec/lastenheft.md#lh-qa-16--veröffentlichungsqualität-und-kompatibilität),
[`LH-FA-26`](../../../spec/lastenheft.md#lh-fa-26--iam-iga-funktionen-als-einbettbare-libraries),
[`LH-RB-13`](../../../spec/lastenheft.md#lh-rb-13--veröffentlichung-über-cloudsmith),
[`LH-RB-15`](../../../spec/lastenheft.md#lh-rb-15--lizenz-mit),
[ADR-0008](0008-generischer-framework-kern.md)

**Schärft:** [`ARC-027`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-028`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-029`](../../../spec/architecture.md#1-komponenten-übersicht),
[`LH-FA-16.a`](../../../spec/specification.md#lh-fa-16a--maven-modul--und-publikationsmodell),
[`LH-FA-17.a`](../../../spec/specification.md#lh-fa-17a--reproduzierbare-publikation-und-api-politik),
[`SPEC-059`](../../../spec/specification.md#spec-059--maven-artefaktkatalog-und-publikationsstatus),
[`SPEC-060`](../../../spec/specification.md#spec-060--bom-inhalt-und-auflösungsregeln),
[`SPEC-061`](../../../spec/specification.md#spec-061--modul-abhängigkeitsregeln),
[`SPEC-062`](../../../spec/specification.md#spec-062--publikationsmetadaten-und-supply-chain),
[`SPEC-063`](../../../spec/specification.md#spec-063--abi--und-versionierungsvertrag),
[`SPEC-064`](../../../spec/specification.md#spec-064--isolierte-verbraucher--und-conformance-tests),
[`SPEC-428`](../../../spec/specification.md#spec-428--initialisierung-und-abschalten),
[`SPEC-065`](../../../spec/specification.md#spec-065--publikations--und-bom-gates),
[`SPEC-066`](../../../spec/specification.md#spec-066--negative-publikationsfixtures),
[`SPEC-107`](../../../spec/specification.md#spec-107--blf-modulmatrix),
[`SPEC-108`](../../../spec/specification.md#spec-108--publikationsinvarianten),
[`SPEC-109`](../../../spec/specification.md#spec-109--oidc--und-keycloak-artefakte),
[`SPEC-103`](../../../spec/specification.md#spec-103--iam-bom-und-publikation),
[`SPEC-110`](../../../spec/specification.md#spec-110--iam-artefaktmatrix),
[`SPEC-199`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-200`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-076`](../../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check),
[`SPEC-111`](../../../spec/specification.md#spec-111--solid-regelmatrix)

## Kontext

[`LH-FA-16`](../../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom) verlangt, das generische
Framework als versionierte Maven-Artefakte mit expliziten öffentlichen APIs und einem importierbaren BOM auszuliefern,
[`LH-FA-17`](../../../spec/lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases) einen
gemeinsam getesteten Release-Train mit einheitlicher Version, API-Kompatibilitätsprüfung und externen
Verbraucherprojekten; [`LH-QA-15`](../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene) und
[`LH-QA-16`](../../../spec/lastenheft.md#lh-qa-16--veröffentlichungsqualität-und-kompatibilität) messen Modulgrenzen,
BOM-Gültigkeit, unveränderliche Versionen und dokumentierte Kompatibilitätsentscheidungen. Der Kern
([`LH-FA-09`](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework))
bleibt als eingebettete Library ohne Kubernetes, Kafka, NATS, Spring, Micronaut und Netzwerk nutzbar; Adapter und
Integrationen sind eigene Artefakte, die nur einbindet, wer sie braucht, und eine Komposition liefert das Framework
nicht: Sie ist Sache der Anwendung. Jedes Release liefert alle spezifizierten Adapter und das Testkit. Interne
Gradle-Module und veröffentlichte Maven-Artefakte sind nicht dasselbe; den Zuschnitt der Publikationsmodule führt die
Modulmatrix ([`SPEC-107`](../../../spec/specification.md#spec-107--blf-modulmatrix)).

Group-ID und Veröffentlichungsweg führt [`SPEC-201`](../../../spec/specification.md#3-defaults-und-konstanten), die
Versionierungs- und Kompatibilitätspolitik und die Kotlin-/JDK-Supportmatrix führen
[`SPEC-200`](../../../spec/specification.md#3-defaults-und-konstanten) und
[`SPEC-199`](../../../spec/specification.md#3-defaults-und-konstanten).

Entscheidungsdruck: Wie viele Artefakte, wie viele BOMs und welcher Versionsrhythmus den Consumern eine konsistente
Auflösung geben, ohne Consumer, die nur den Kern nutzen, mit der Technologie nicht genutzter Adapter zu belasten.

Die Versionierung der Integrationsverträge (Pfad bzw. Typ mit Versionssuffix, tolerante Leser) gibt
[`LH-FA-08`](../../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung) im Kern vor;
die Form führt die Spezifikation ([`LH-FA-08.a`](../../../spec/specification.md#lh-fa-08a--api-versionierung)). Eine
eigene Entscheidung dazu führt diese ADR nicht: Die verbleibende Wahl der Schreibweise ist ein akzeptiertes Negativ.

## Entscheidung

Wir wählen **modulare Maven-Artefakte, ein BOM und einen gemeinsamen Release-Train, in dem jedes Release alle
BLF-Artefakte veröffentlicht**.

1. Ein gemeinsamer Release-Train vergibt eine Version an alle BLF-Artefakte
   ([`SPEC-108`](../../../spec/specification.md#spec-108--publikationsinvarianten) Nr. 1).
2. Ein öffentliches `blf-bom` (`packaging=pom`) verwaltet über `dependencyManagement` jedes eigene BLF-JAR des Release
   und ausschließlich diese und pinnt keine Drittanbieter-BOMs
   ([`SPEC-060`](../../../spec/specification.md#spec-060--bom-inhalt-und-auflösungsregeln),
   [`SPEC-108`](../../../spec/specification.md#spec-108--publikationsinvarianten) Nr. 2). Das IAM-BOM (`open-iam-bom`)
   ist logisch getrennt und in [`SPEC-103`](../../../spec/specification.md#spec-103--iam-bom-und-publikation) geregelt.
   **Geltungsbereich:** Nr. 1 und 2 (Version und BOM) entscheiden allein für die BLF-Familie; Version und BOM der
   IAM-Familie führen [`SPEC-103`](../../../spec/specification.md#spec-103--iam-bom-und-publikation) und
   [`SPEC-200`](../../../spec/specification.md#3-defaults-und-konstanten). Nr. 3 und 5 bis 8 gelten für beide Familien,
   Nr. 4 für den Kern.
3. Kern, IAM-Module, Adapter, Integrationen und Testkit sind getrennte Artefakte; eine Komposition ist kein Artefakt.
   Kein Adapter und keine Integration ist bevorzugt, und weitere können hinzukommen
   ([`LH-FA-16`](../../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom) b)). Die Artefaktzahl ist
   keine Entscheidung dieser ADR: Den Zuschnitt führen
   [`SPEC-059`](../../../spec/specification.md#spec-059--maven-artefaktkatalog-und-publikationsstatus),
   [`SPEC-107`](../../../spec/specification.md#spec-107--blf-modulmatrix),
   [`SPEC-110`](../../../spec/specification.md#spec-110--iam-artefaktmatrix) (IAM) und für `blf-security-oidc`
   [`SPEC-109`](../../../spec/specification.md#spec-109--oidc--und-keycloak-artefakte). Entschieden ist: Jedes Release
   veröffentlicht jedes Artefakt dieses Zuschnitts, mit dokumentierter öffentlicher API und Abhängigkeitsgrenze und
   bestandenen Release-Gates; erfüllt ein Artefakt das nicht, wird nichts veröffentlicht, ausgelassen wird keines.
4. Der Framework-Kern hängt von keinem IAM-Modul ab ([ADR-0008](./0008-generischer-framework-kern.md)) und bleibt
   zusätzlich frei von Spring-, Micronaut-, Kafka-, NATS-, Kubernetes- und Datenbanktreiber-Abhängigkeiten. Jede
   Komposition der Anwendung nutzt denselben Engine-Kern
   ([`SPEC-061`](../../../spec/specification.md#spec-061--modul-abhängigkeitsregeln)).
5. Die Release-Gates prüfen BOM und POM, Modulgrenzen, API- und Binärkompatibilität, externe Maven- und Gradle-Consumer
   sowie Conformance; unvollständige oder fehlgeschlagene Gates blockieren
   ([`SPEC-065`](../../../spec/specification.md#spec-065--publikations--und-bom-gates)). Das Verhältnis von
   `make module-boundary-check` zu `make architecture-check` (Teilmenge und Alias) legt
   [`SPEC-065`](../../../spec/specification.md#spec-065--publikations--und-bom-gates) fest; Regeln dafür führen
   [`SPEC-076`](../../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check) und
   [`SPEC-111`](../../../spec/specification.md#spec-111--solid-regelmatrix).
6. Eine veröffentlichte Koordinate wird nie überschrieben
   ([`SPEC-108`](../../../spec/specification.md#spec-108--publikationsinvarianten) Nr. 6). Die Versionierungs- und
   Kompatibilitätspolitik führt [`SPEC-200`](../../../spec/specification.md#3-defaults-und-konstanten).
7. Koordinaten, Veröffentlichungsweg und Lizenz sind Vorgaben des Auftraggebers: Veröffentlicht wird ausschließlich in
   ein öffentliches Maven-Repository bei Cloudsmith, nicht über Maven Central
   ([`LH-RB-13`](../../../spec/lastenheft.md#lh-rb-13--veröffentlichung-über-cloudsmith)), und jedes Artefakt steht
   unter MIT ([`LH-RB-15`](../../../spec/lastenheft.md#lh-rb-15--lizenz-mit)). Die Werte stehen in
   [`SPEC-201`](../../../spec/specification.md#3-defaults-und-konstanten) und
   [`SPEC-062`](../../../spec/specification.md#spec-062--publikationsmetadaten-und-supply-chain); Verbraucher beziehen
   die Artefakte über die Repository-Adresse, die die Release-Dokumentation nennt
   ([`SPEC-064`](../../../spec/specification.md#spec-064--isolierte-verbraucher--und-conformance-tests)). Diese ADR
   trifft dazu keine eigene Entscheidung. Für die Gates folgt daraus: Die Release-Konfiguration nennt als
   Veröffentlichungsziel genau dieses Repository und kein weiteres; das isolierte Test-Repository der
   Veröffentlichungsprüfung ist kein Veröffentlichungsziel
   ([`SPEC-065`](../../../spec/specification.md#spec-065--publikations--und-bom-gates) (g)); den Text der Lizenz trägt
   jedes veröffentlichte Artefakt, ein JAR als `META-INF/LICENSE`, ein POM ohne JAR als Kommentar
   ([`SPEC-062`](../../../spec/specification.md#spec-062--publikationsmetadaten-und-supply-chain)); der Consumer-Smoke
   vor der Veröffentlichung blockiert, der Lauf über die Repository-Adresse danach steht als `postPublicationSmoke` im
   Release-Nachweis, und ein Fehler dort wird mit einem neuen Release korrigiert, nie durch Überschreiben.

8. Jedes veröffentlichte JAR außer `-sources.jar` und `-javadoc.jar` trägt eine Versionsangabe, und die Initialisierung
   weist unverträgliche Modulversionen ab
   ([`SPEC-062`](../../../spec/specification.md#spec-062--publikationsmetadaten-und-supply-chain),
   [`SPEC-428`](../../../spec/specification.md#spec-428--initialisierung-und-abschalten) Nr. 10,
   [`LH-FA-26`](../../../spec/lastenheft.md#lh-fa-26--iam-iga-funktionen-als-einbettbare-libraries)), weil Plattformen
   keine Versionen erzwingen ([`SPEC-060`](../../../spec/specification.md#spec-060--bom-inhalt-und-auflösungsregeln)).

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Ein einziges Framework-JAR | Ein Artefakt, eine Version, kein BOM; einfachster Einstieg | Jeder Consumer erhält die Technologie aller Adapter (Spring, Micronaut, Kafka, NATS, Datenbanktreiber), obwohl [`LH-FA-16`](../../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom) den Betrieb des Kerns ohne sie verlangt; die öffentlichen API-Grenzen nach [`LH-QA-15`](../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene) ließen sich nicht je Modul prüfen |
| B — Viele einzeln versionierte Libraries ohne BOM | Jedes Modul veröffentlicht unabhängig; kleine Änderungen erzwingen kein Gesamt-Release | [`LH-FA-17`](../../../spec/lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases) verlangt eine einheitliche Version im gemeinsam getesteten Release-Train und [`LH-FA-16`](../../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom) die Auflösung ohne Einzelversionen; Consumer müssten Versionssätze selbst abstimmen, und die Kompatibilitätsmatrix wüchse mit jedem Modul |
| C — Mehrere BOMs derselben Artefaktfamilie (etwa Core und Adapter) | Versionssätze je Artefaktgruppe; ein Consumer des Kerns importiert nichts Verteiltes | [`LH-FA-16`](../../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom) verlangt ein importierbares BOM; mehrere BOMs derselben Familie können widersprüchliche Versionen für dieselbe Koordinate setzen; die Trennung von `blf-bom` und `open-iam-bom` ist etwas anderes: Sie verwalten disjunkte Koordinaten, und das IAM-BOM nennt die kompatible BLF-Versionsspanne, statt BLF-Koordinaten selbst zu setzen ([`SPEC-103`](../../../spec/specification.md#spec-103--iam-bom-und-publikation), [`SPEC-200`](../../../spec/specification.md#3-defaults-und-konstanten)) |
| D — Nichts tun: Veröffentlichung als Quellbaum, Consumer bauen selbst | Kein Publikations- und Gate-Aufwand | [`LH-FA-16`](../../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom) und [`LH-FA-17`](../../../spec/lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases) verlangen veröffentlichte, versionierte Artefakte mit Consumer-Smoke, Provenienz und unveränderlichen Koordinaten; ein Consumer-Build gegen den Quellbaum belegt keines davon |
| **E — Modulare Artefakte, ein BOM, gemeinsamer Release-Train** | Consumer wählen Bausteine und Adapter und erhalten konsistente Versionen aus einem Satz; der Release-Kandidat ist als Ganzes testbar ([`SPEC-064`](../../../spec/specification.md#spec-064--isolierte-verbraucher--und-conformance-tests)) | Ein koordinierter Release-Prozess ist nötig; ein BOM erzwingt keine Laufzeitkompatibilität (Gradle-Plattformen sind keine strikten Versionssperren), Konflikte und Overrides sind zusätzlich zu testen ([`SPEC-060`](../../../spec/specification.md#spec-060--bom-inhalt-und-auflösungsregeln)) |

### Prüfung der Verträglichkeit

| Option | Pro | Contra |
|---|---|---|
| **A — Versionsangabe je JAR, geprüft bei der Initialisierung (gewählt)** | Wirkt unabhängig vom Build-Werkzeug des Consumers | Entfernt Umpacken die Angabe, bleibt das Modul ungeprüft |
| B — Erzwungene Versionen über Plattform oder Build-Plugin | Fehler schon beim Bauen | Verlangt vom Consumer ein Werkzeug; Maven-Import und Gradle-Plattform erzwingen nichts |
| C — Allein das BOM und ein Hinweis in der Dokumentation | Kein Aufwand | Überschriebene Versionen starten und scheitern erst beim Aufruf |

## Konsequenzen

- Positiv: Ein Consumer wählt Bausteine und Adapter und setzt keine BLF-Einzelversion; das BOM fügt keine JARs
  automatisch hinzu.
- Negativ: Eine BLF-Version über der Spanne, die ein IAM-Release nennt, startet auch dann nicht, wenn sie nur Fehler
  behebt; sie braucht ein IAM-Release mit neuer Spanne.
- Positiv: Das BOM führt jeden Adapter; ein fehlender oder verwaister Eintrag lässt die Veröffentlichung scheitern
  (`P-01`, `P-02`, [`SPEC-066`](../../../spec/specification.md#spec-066--negative-publikationsfixtures)).
- Negativ: Der gemeinsame Release-Train zwingt ein Artefakt ohne eigene Änderung in jedes Release; ob das den Aufwand
  rechtfertigt, misst der Trigger über den Anteil neu veröffentlichter, unveränderter Artefakte.
- Negativ: Ein einzelner Adapter, der ein Gate nicht besteht, blockiert das gesamte Release.
- Negativ: Kotlin-ABI und Java-Interoperabilität brauchen explizite API-Reviews
  ([`SPEC-063`](../../../spec/specification.md#spec-063--abi--und-versionierungsvertrag)); der ABI-Vergleich entfällt
  für eine noch nicht freigegebene Erstversion.
- Negativ: BOMs von Spring Boot, Micronaut und anderen Dritten ersetzt BLF nicht; Versionskonflikte mit ihnen sind im
  Consumer-Smoke zu finden, nicht im BOM zu verhindern
  ([`SPEC-060`](../../../spec/specification.md#spec-060--bom-inhalt-und-auflösungsregeln)).
- Folgepflicht: Ein neues Modul des Zuschnitts ([`SPEC-107`](../../../spec/specification.md#spec-107--blf-modulmatrix))
  braucht vor dem Release dokumentierte öffentliche API und bestandene Gates (Entscheidungspunkt 3;
  [`SPEC-059`](../../../spec/specification.md#spec-059--maven-artefaktkatalog-und-publikationsstatus),
  [`SPEC-062`](../../../spec/specification.md#spec-062--publikationsmetadaten-und-supply-chain)).

## Fitness Function (falls maschinell prüfbar)

| Gate | Prüfgegenstand | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Modulgrenzen | Alias der Modulgrenzen-Regeln von `make architecture-check` ([`SPEC-065`](../../../spec/specification.md#spec-065--publikations--und-bom-gates), Regeln: [`SPEC-076`](../../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check)); `P-03` und `P-04` sind `ARCH-NEG-02` und `ARCH-NEG-01` ([`SPEC-066`](../../../spec/specification.md#spec-066--negative-publikationsfixtures)) | `make module-boundary-check` |
| BOM | Genau ein Eintrag je veröffentlichtem BLF-JAR, keine Drittanbieter-Einträge, Versionen gleich der BOM-Version ([`SPEC-060`](../../../spec/specification.md#spec-060--bom-inhalt-und-auflösungsregeln); `P-01`, `P-02`) | `make bom-check` |
| API | JVM-/Kotlin-ABI gegen das freigegebene Baseline-Release; ein nicht genehmigter Bruch blockiert ([`SPEC-063`](../../../spec/specification.md#spec-063--abi--und-versionierungsvertrag); `P-05`) | `make api-compatibility-check` |
| Consumer | Externe Maven- und Gradle-Auflösung ausschließlich aus dem Release-Kandidaten-Repository, blockierend vor der Veröffentlichung, und nach der Veröffentlichung über die Repository-Adresse der Release-Dokumentation mit dem Ergebnis `postPublicationSmoke` im Release-Nachweis, Smoke der Basiskomposition ([`SPEC-064`](../../../spec/specification.md#spec-064--isolierte-verbraucher--und-conformance-tests); `P-08`) | `make consumer-smoke` |
| Publikation | Pflichtchecks tatsächlich ausgeführt und für denselben Commit und Release-Kandidaten gültig; fehlende oder übersprungene Pflichtchecks blockieren; im Test-Repository vor dem Hochladen zu Cloudsmith Signatur nach SPEC-168 je Datei, SHA-256 im Release-Manifest, POM-Elemente, `-sources`/`-javadoc`, keine bereits veröffentlichte Version, die Lizenz MIT in POM, SBOM und `LICENSE` und ihr Text in jedem Artefakt, genau ein Veröffentlichungsziel in der Release-Konfiguration, alle Artefakte beider Matrizen im Kandidaten und in ihrem BOM (Nr. 3) und die Versionsangabe je JAR (Nr. 8) ([`SPEC-065`](../../../spec/specification.md#spec-065--publikations--und-bom-gates), dort vollständig; `P-07`) | `make publication-check` |

Exit-Codes und Fixtures der Gates legen
[`SPEC-065`](../../../spec/specification.md#spec-065--publikations--und-bom-gates) und
[`SPEC-066`](../../../spec/specification.md#spec-066--negative-publikationsfixtures) fest.

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- der Anteil der Artefakte aus [`SPEC-107`](../../../spec/specification.md#spec-107--blf-modulmatrix), die ein Release
  ohne Quelländerung gegenüber dem Vorgänger-Release neu veröffentlicht, die Hälfte der Artefakte in zwei
  aufeinanderfolgenden Releases übersteigt (Messgröße: dieser Anteil je Release; die Artefakte führt das
  Release-Manifest nach [`SPEC-067`](../../../spec/specification.md#spec-067--sbom-manifest-und-artefaktzuordnung), die
  Quelländerung ergibt der Vergleich der Quellverzeichnisse ihrer Gradle-Projekte zwischen den Revisionen beider
  Releases);
- `make api-compatibility-check` ([`SPEC-079`](../../../spec/specification.md#spec-079--api-abi-kompatibilitätsvertrag))
  für dasselbe Artefakt in zwei aufeinanderfolgenden Releases einen genehmigten Bruch ausweist (`breakingChanges`);
- ein Consumer-Konflikt im `make consumer-smoke` (`P-08`) nur durch das Pinnen einer Drittanbieter-Version im BOM lösbar
  ist;
- die Versionierungspolitik ([`SPEC-200`](../../../spec/specification.md#3-defaults-und-konstanten)) oder die
  Supportmatrix ([`SPEC-199`](../../../spec/specification.md#3-defaults-und-konstanten)) ein Artefakt nicht im
  gemeinsamen Release-Train tragen kann.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-23 | Proposed | — |
| 2026-12-01 | Accepted | — |
