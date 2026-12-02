# ADR-0037: Aufbau der Referenzanwendung: Komposition und Schichtung

**Status:** Accepted

**Datum:** 2026-11-28

**Autor:** Architekturentwurf

**Bezug:**
[`LH-QA-04`](../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
[`LH-QA-19`](../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung),
[`LH-QA-21`](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
[`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
[`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen),
[ADR-0001](0001-hexagonale-kotlin-module.md), [ADR-0007](0007-deploymentunabhaengiges-framework.md),
[ADR-0019](0019-web-framework-referenzanwendung-betriebsadapter.md),
[ADR-0039](0039-keycloak-als-identity-provider-der-referenzanwendung.md),
[ADR-0040](0040-governance-rollen-anfragen-funktionstrennung.md),
[ADR-0036](0036-kafka-als-produkt-des-broker-adapters.md),
[ADR-0056](0056-ausdrueckliche-initialisierung-und-integrationen.md),
[ADR-0020](0020-persistenz-und-messagingprodukt.md), [ADR-0021](0021-workflow-engine.md),
[`LH-QA-09`](../../../spec/lastenheft.md#lh-qa-09--betrieb-in-einem-jvm-prozess-ohne-verteilte-infrastruktur),
[`LH-QA-05`](../../../spec/lastenheft.md#lh-qa-05--api-performance),
[`LH-QA-23`](../../../spec/lastenheft.md#lh-qa-23--sicherheit-sicherheitsgrenzen-und-secret-redaktion),
[ADR-0062](0062-zugangsdaten-ueber-secretprovider.md), [ADR-0063](0063-gepinnte-werkzeuge-und-testumgebungen.md)

**Schärft:** [`ARC-010`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-069`](../../../spec/architecture.md#arc-069--referenzanwendung-und-funktionsnachweis),
[`SPEC-101`](../../../spec/specification.md#spec-101--bootstrap-in-der-jvm-der-anwendung),
[`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis),
[`SPEC-283`](../../../spec/specification.md#spec-283--funktionsnachweis-durch-die-referenzanwendung),
[`SPEC-187`](../../../spec/specification.md#spec-187--referenzbestückung-der-referenzanwendung),
[`SPEC-086`](../../../spec/specification.md#spec-086--testumgebung-und-kompositionsmatrix),
[`SPEC-188`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-203`](../../../spec/specification.md#spec-203--leistungs--skalierungs--und-wiederherstellungsmessung),
[`SPEC-298`](../../../spec/specification.md#spec-298--produktbindung-der-adapter-und-bestückung-weiterer-kompositionen)

## Kontext

[ADR-0001](0001-hexagonale-kotlin-module.md) legt die hexagonale Schichtung des Frameworks fest; die Komposition, die
Driving- und Driven-Seite verdrahtet, ist kein Modul des Frameworks, sondern Sache der Anwendung
([`SPEC-101`](../../../spec/specification.md#spec-101--bootstrap-in-der-jvm-der-anwendung)). Die Referenzanwendung ist
die Anwendung, die das Projekt zum Nachweis bereitstellt: Sie bildet in jedem Release die Basiskomposition und die
weitere Komposition (mit Broker, Workflow-Engine, mehreren Services und Kubernetes-Testbereitstellung)
([`SPEC-283`](../../../spec/specification.md#spec-283--funktionsnachweis-durch-die-referenzanwendung) Nr. 2). Sie ist
kein veröffentlichtes Artefakt und steht nicht im BOM. Zu entscheiden ist, wie sie aufgebaut ist, damit der Nachweis
aussagekräftig bleibt: Die Prüfung des Frameworks im E2E ist nur so viel wert wie die Komposition, in der sie läuft;
eine Komposition, die Fachlogik enthält oder Adapter an den Ports vorbei aufruft, belegt nicht das Framework, sondern
sich selbst.

Entscheidungsdruck: Ohne festgelegten Aufbau wächst die Komposition der Referenzanwendung zur zweiten Fachschicht, und
die Parität der Kompositionen
([`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen))
bewiese nur, dass zwei Verdrahtungen gleich sind. Der Aufbau ist zugleich das Beispiel, das die Anwender-Anleitung zur
Komposition (`docs/user/komposition.md`) beschreibt.

Zugangsdaten: [`SPEC-187`](../../../spec/specification.md#spec-187--referenzbestückung-der-referenzanwendung) setzt
einen `SecretProvider` der Referenzanwendung voraus, sagt aber nicht, woher er die Werte nimmt; Verwahrung und Rotation
legt das Framework nicht fest ([ADR-0062](0062-zugangsdaten-ueber-secretprovider.md)). Was er liefert, darf in keiner
Meldung, keinem Log und keiner Spur erscheinen
([`LH-QA-23`](../../../spec/lastenheft.md#lh-qa-23--sicherheit-sicherheitsgrenzen-und-secret-redaktion)).

## Entscheidung

Wir wählen **eine Referenzanwendung mit Kompositionen, die nur verdrahten: je Komposition eine
Wurzel (Bootstrap), die als einzige Stelle Driving- und Driven-Adapter und deren Ports kennt, ohne Fachregel, mit dem
REST-Driving-Adapter der Anwendung in einem eigenen Modul der Referenzanwendung und mit denselben Hexagon-Regeln wie das
Framework**.

1. **Eine Wurzel je Komposition.** Die Basiskomposition und die weitere Komposition haben je eine Wurzel. Sie bindet
   Kern, IAM-Module, Typmodule und die Adapter der Bestückung
   ([`SPEC-187`](../../../spec/specification.md#spec-187--referenzbestückung-der-referenzanwendung)) an die Ports
   ([`ARC-010`](../../../spec/architecture.md#1-komponenten-übersicht)). Sie enthält keine Fachregel
   ([`SPEC-035`](../../../spec/specification.md#spec-035--geschäftslogik-verbot-in-adaptern)). Sie konfiguriert den
   OIDC-Adapter mit dem Identity Provider ([ADR-0039](0039-keycloak-als-identity-provider-der-referenzanwendung.md)).
   Sie ruft die Initialisierung selbst auf ([ADR-0056](0056-ausdrueckliche-initialisierung-und-integrationen.md)) und
   bindet keine Integration für ein Anwendungsframework. Als Messaging-Adapter bindet die weitere Komposition den für
   Kafka ([ADR-0036](0036-kafka-als-produkt-des-broker-adapters.md)), als Web-Framework Ktor
   ([`SPEC-187`](../../../spec/specification.md#spec-187--referenzbestückung-der-referenzanwendung) Nr. 1, 10 und 11).
2. **Dieselben Bausteine, verschiedene Wurzeln.** Die Kompositionen unterscheiden sich nur in den Adaptern und in der
   Wurzel; Kern, Anwendungsschicht und Typmodule sind dieselben. Was in der einen Komposition fachlich gilt, gilt auch
   in der anderen.
3. **Der REST-Driving-Adapter gehört der Anwendung.** Er liegt in einem eigenen Modul der Referenzanwendung, ruft nur
   Driving Ports auf und bildet Transport-DTOs ab (`HEX-03`,
   [`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis)); der REST-Vertrag selbst
   bleibt Festlegung des Frameworks. Welches Web-Framework er nutzt, entscheidet
   [ADR-0019](0019-web-framework-referenzanwendung-betriebsadapter.md).
4. **Die Hexagon-Regeln gelten auch für die Referenzanwendung.** Der `architecture-check` läuft über ihre Komposition
   ([`ARC-035`](../../../spec/architecture.md#1-komponenten-übersicht)): Keine Kante von Kern oder Anwendungsschicht in
   ein Modul der Referenzanwendung, keine Fachregel in einer Wurzel oder einem Adapter, keine Wurzel, die nach innen
   greift, ohne einen Port zu nutzen.
5. **Kein Artefakt der Library.** Die Referenzanwendung steht nicht im BOM und trägt keine Kompatibilitätszusage
   ([`SPEC-283`](../../../spec/specification.md#spec-283--funktionsnachweis-durch-die-referenzanwendung) Nr. 1); ihr
   Aufbau ist ein Beispiel, keine Vorgabe für andere Anwendungen.

6. **Nachweisträger für das Framework.** Die Basiskomposition ist die Anwendung, in der Fitness Functions der
   Framework-ADRs laufen; die Framework-ADRs nennen sie nicht, der Verweis zeigt von hier aufwärts. Welche Läufe gegen
   die Referenzanwendung führen, legt
   [`SPEC-283`](../../../spec/specification.md#spec-283--funktionsnachweis-durch-die-referenzanwendung) Nr. 2 fest;
   welche Entscheidung ein Lauf trägt, steht in deren Fitness Function. Diese ADR führt dafür keine eigene Liste.
7. **Workflow-Engine.** Die weitere Komposition bindet den Prozess-Adapter `blf-process-temporal` und betreibt Temporal;
   die Basiskomposition bindet keinen Prozess-Adapter. Die Wahl gilt allein der Referenzanwendung; das Framework
   bevorzugt keine Engine ([ADR-0021](0021-workflow-engine.md)). Lizenz und Images prüft sie wie ihre übrigen
   Bestandteile ([ADR-0020](0020-persistenz-und-messagingprodukt.md)).
8. **Nachweis allein über die öffentlichen Ports.** Der Messbestand der Leistungsmessung entsteht über die Driving Ports
   der gemessenen Komposition, nie durch unmittelbares Schreiben in die Datenhaltung
   ([`SPEC-203`](../../../spec/specification.md#spec-203--leistungs--skalierungs--und-wiederherstellungsmessung) Nr. 1),
   in der Messumgebung nach [`SPEC-188`](../../../spec/specification.md#3-defaults-und-konstanten). Funktionen ohne
   REST-Schnittstelle ruft die Anwendung in ihrem Prozess auf, so den Snapshot-Vergleich (`E2E-030`,
   [`SPEC-085`](../../../spec/specification.md#spec-085--verbindlicher-framework-e2e-katalog)).
9. **Zugangsdaten aus Dateien des Betriebs.** Der `SecretProvider` der Referenzanwendung
   ([ADR-0062](0062-zugangsdaten-ueber-secretprovider.md)) liest den Wert zu einer Referenz bei jedem `resolve` aus
   einer Datei. Den Pfad je Referenz nennt allein ihre Betriebskonfiguration, nie den Wert. Kein Wert und keine Datei
   mit Wert liegt im Repository.
   - a) **Nur ein vollständiger Wert:** Jede Art steht als vollständige Struktur in der Datei, auch Passwort und
     Bearer-Token. `resolve` nimmt sie nur an, wenn die ganze Datei dem Format ihrer Art entspricht und kein
     Pflichtfeld leer ist; eine leere, abgeschnittene oder sonst ungültige Datei lässt `resolve` ohne Wert scheitern.
     Ob das vorübergehend ist, entscheidet der Aufrufer
     ([`SPEC-095`](../../../spec/specification.md#spec-095--berechtigungs--und-mandantengrenzen) f) (2)). Das Format
     je Art legt die Spezifikation fest.
   - b) **Meldung ohne Inhalt:** Scheitert `resolve`, nennen Meldung und Ursachenkette Referenz und Pfad, nie einen
     Teil des Inhalts; eine Ausnahme des Parsers hängt der Provider nicht als Ursache an.
   - c) **Rotation:** Zugesagt ist die Wirkung ab dem nächsten Versuch
     ([`SPEC-095`](../../../spec/specification.md#spec-095--berechtigungs--und-mandantengrenzen) f) (1)) für eine
     Einbindung, die einen Tausch der Datei durchreicht, etwa ein eingebundenes Verzeichnis, in dem der Betreiber die
     Datei per Umbenennen tauscht. Eine einzeln eingebundene Datei sieht ein Umbenennen auf dem Host nicht
     ([`belege/0037/`](belege/0037/README.md)); dort wirkt eine Rotation erst mit einem neuen Container. Wie
     Compose-Secrets, Kubernetes und Swarm einbinden, ist Annahme ohne abgelegte Fundstelle.
   - d) **Testumgebungen:** Das Skript des Laufs erzeugt jeden Wert neu, legt die Datei in einem Verzeichnis des Laufs
     außerhalb des Arbeitsbaums ab und entfernt sie am Ende, wie heute das Zertifikat; den Pfad erhält der Test aus der
     Umgebung ([ADR-0063](0063-gepinnte-werkzeuge-und-testumgebungen.md) Nr. 4).

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| **A — Wurzel je Komposition, REST-Adapter in der Anwendung, Hexagon-Regeln auch hier (gewählt)** | Der Nachweis belegt das Framework und nicht die Verdrahtung; die Parität der Kompositionen ist aussagekräftig, weil sie sich nur in Adaptern und Wurzel unterscheiden; die Regeln sind dieselben wie im Framework und mit demselben Werkzeug prüfbar; die Referenz ist ein tragfähiges Beispiel für die Anleitung | Eine zusätzliche Prüfung des `architecture-check` über die Referenzanwendung; zwei Wurzeln zu pflegen |
| B — Kompositionen als Module des Frameworks (`blf-runtime-*`) | Eine Anwendung bindet eine fertige Komposition ein; kein Verdrahtungsaufwand | Das Framework legte Komposition, Adapter und Produkte fest, die die Anwendung wählen soll; die Komposition wäre Teil des Kompatibilitätsvertrags; widerspricht der Trennung von Framework und Anwendung |
| C — Eine Wurzel für alle Kompositionen, gesteuert über Konfiguration | Weniger Code; ein Start | Die Basiskomposition hinge im Classpath an den Adaptern der verteilten Komposition (Messaging, Workflow); [`LH-QA-09`](../../../spec/lastenheft.md#lh-qa-09--betrieb-in-einem-jvm-prozess-ohne-verteilte-infrastruktur) (Betrieb ohne verteilte Infrastruktur) wäre nur über Konfiguration, nicht über den Aufbau belegt |
| D — Komposition und Adapter in einem Modul ohne Schichtprüfung | Geringster Aufwand | Adapter und Wurzel sind nicht unterscheidbar, die Hexagon-Regeln nicht prüfbar; eine Fachregel in der Wurzel fiele nicht auf |

Zur Workflow-Engine der weiteren Komposition:

| Option | Pro | Contra |
|---|---|---|
| **A — Der mitgelieferte Prozess-Adapter mit Temporal (gewählt)** | Der Nachweis läuft an einem veröffentlichten Artefakt des Release; keine eigene Adapterpflege | Ein Server mit eigener Datenhaltung in Testumgebung und Messung; die Anwender-Beispiele zeigen eine Engine |
| B — Kein Prozess-Adapter, der Worker des Frameworks auch in der weiteren Komposition | Kein zusätzlicher Server | [`SPEC-086`](../../../spec/specification.md#spec-086--testumgebung-und-kompositionsmatrix) verlangt dort eine Workflow-Engine; der Adapter bliebe ohne Lauf in einer Anwendung |
| C — Eigener Adapter der Referenzanwendung für eine andere Engine | Zeigt, dass der Prozess-Port austauschbar ist | Eigener Code ohne Zusage; der veröffentlichte Adapter wäre nicht nachgewiesen |
| D — Prozess-Adapter in beiden Kompositionen | Ein Ausführungsweg | Der Betrieb ohne verteilte Infrastruktur wäre nicht belegt ([`LH-QA-09`](../../../spec/lastenheft.md#lh-qa-09--betrieb-in-einem-jvm-prozess-ohne-verteilte-infrastruktur)) |

Woher der `SecretProvider` der Referenzanwendung die Werte nimmt:

| Option | Pro | Contra |
|---|---|---|
| **A — Dateien des Betriebs, bei jedem `resolve` gelesen (gewählt)** | Rotation ohne Neustart, wo die Einbindung den Tausch durchreicht; kein Produkt | Dateirechte und Einbindung sind Pflicht des Betreibers; eine einzeln eingebundene Datei sieht keinen Tausch; je Art ein Format; jeder Versuch liest eine Datei |
| B — Umgebungsvariablen | Am einfachsten | Der Wert lebt mit dem Prozess in dessen Umgebung und in Abzügen; Rotation nur mit Neustart, gegen die Haltedauer von [ADR-0062](0062-zugangsdaten-ueber-secretprovider.md) Nr. 2 |
| C — Adapter zu einer Geheimnisverwaltung (etwa Vault) | Betriebsnah, Rotation und Audit dort | Produkt und Client-Bibliothek in der Referenzanwendung; ein Dienst mehr in jeder Testumgebung |
| D — Nur Testdoppel, die Anleitung verlangt eine eigene Umsetzung | Kein Code | [`SPEC-187`](../../../spec/specification.md#spec-187--referenzbestückung-der-referenzanwendung) setzt einen Provider der Referenzanwendung voraus; der Nachweis liefe ohne Betriebsweg |

## Konsequenzen

- Positiv: Der E2E-Nachweis ([`LH-QA-21`](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme))
  prüft das Framework in zwei Kompositionen, die nur Verdrahtung unterscheidet.
- Positiv: Die Referenzanwendung ist das lauffähige Beispiel zur Anleitung `docs/user/komposition.md`; was dort steht,
  zeigt sie.
- Negativ: Die Referenzanwendung ist Code des Projekts, der geprüft, gebaut und gepflegt wird, ohne Zusage an Dritte;
  die zweite Komposition verdoppelt die Pflege der Wurzel und ihrer E2E-Läufe, und beide gehören zu jedem Release.
- Negativ: Der REST-Adapter in der Anwendung ist kein Baustein des Frameworks; wer REST braucht, baut ihn nach dem
  REST-Vertrag selbst und kann sich am Aufbau der Referenzanwendung orientieren.
- Negativ, akzeptiert: Überschreibt der Betreiber die Datei an Ort und Stelle, ohne sie zu kürzen, kann ein neuer
  Anfang mit einem alten Rest eine gültige Struktur ergeben; das Ziel lehnt die Anmeldung dann ab, und der Auftrag
  endet dauerhaft ([`LH-FA-05`](../../../spec/lastenheft.md#lh-fa-05--provisionierung) d)). Grund: Eine leere oder
  abgeschnittene Datei weist Nr. 9 a) ab, und die Anleitung verlangt den Tausch per Umbenennen (Nr. 9 c)).
- Negativ, akzeptiert: Kein Gate sucht Zugangsdaten in versionierten Dateien. Dass keiner im Repository liegt, halten
  die Skripte, die Werte außerhalb des Arbeitsbaums erzeugen, und das Review.
- Folgepflicht (Spezifikation): Quelle des `SecretProvider` und Format je Art als vollständige Struktur in
  [`SPEC-187`](../../../spec/specification.md#spec-187--referenzbestückung-der-referenzanwendung).
- Folgepflicht (Code): der `SecretProvider` der Referenzanwendung; die Skripte der Testumgebungen legen die Werte als
  Datei des Laufs ab; die Anleitung zum Betrieb nennt den Tausch per Umbenennen in einem eingebundenen Verzeichnis.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Hexagon-Regeln über die Komposition ([`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis)) | `HEX-01` bis `HEX-06` gelten für die Module der Referenzanwendung; eine Fachregel in einer Wurzel oder einem Adapter, eine Kante von Kern oder Anwendungsschicht nach außen und ein Aufruf eines Driven Adapters aus einem Driving Adapter lassen den Check fehlschlagen | `make architecture-check` |
| Vertragsfälle `SPV-CT` ([`SPEC-500`](../../../spec/specification.md#spec-500--vertragsfälle-weiterer-driven-ports)) | Für den Provider der Referenzanwendung: je Art ein Wert, Wechsel des Werts, unbekannte Referenz ohne Wert in der Meldung | `make contract-test` |
| Test des `SecretProvider` | Je Art: eine leere, eine abgeschnittene und eine ungültige Datei lassen `resolve` mit einer Ausnahme scheitern, deren Meldung und Ursachenkette keinen Teil des Inhalts tragen; nach dem Tausch per Umbenennen im eingebundenen Verzeichnis liefert `resolve` den neuen Wert ohne Neustart (Nr. 9 a) bis c)) | `make test` |
| Konformitätssuite ([`LH-FA-11`](../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen)) | Dieselben fachlichen Fälle laufen in der Basiskomposition und in der weiteren Komposition mit gleichem Ergebnis | `make conformance-check` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- das Lastenheft eine Komposition als Lieferung des Frameworks verlangt (Option B);
- die weitere Komposition der Referenzanwendung Adapter braucht, die der Basiskomposition widersprechen (Option C
  zum Aufbau);
- der `architecture-check` die Referenzanwendung nicht erfassen kann;
- eine Framework-ADR eine Fitness Function verlangt, die die Basiskomposition nicht ausführen kann;
- der mitgelieferte Prozess-Adapter entfällt oder seine Engine oder deren Server nicht mehr unter einer erlaubten
  Lizenz verfügbar ist;
- ein Betrieb der Referenzanwendung Zugangsdaten ohne eingebundene Datei oder mit Audit je Abruf verlangt (Option C zu
  Nr. 9).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-25 | Proposed | — |
| 2026-12-02 | Ergänzt, weiter Proposed: Zugangsdaten aus Dateien des Betriebs (Nr. 9) | — |
| 2026-12-02 | Nr. 9 nach Durchsicht in getrenntem Kontext, weiter Proposed: nur vollständige Werte, Meldung ohne Inhalt, Rotation je Einbindung mit Beleg, Kontext | Review-Report [`2026-12-02-adr-0021-0060-ergaenzung.md`](../../reviews/2026-12-02-adr-0021-0060-ergaenzung.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
| 2026-12-02 | Accepted nach Durchsicht in getrenntem Kontext ohne HIGH und Freigabe des Operators | Review-Report [`2026-12-02-adr-0021-0060-ergaenzung.md`](../../reviews/2026-12-02-adr-0021-0060-ergaenzung.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
