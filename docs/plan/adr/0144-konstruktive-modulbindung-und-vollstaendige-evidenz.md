# ADR-0144: Konstruktive Modulbindung und vollständige Evidenz

**Status:** Accepted

**Datum:** 2026-12-21

**Autor:** OpenAI Codex (Architect)

**Bezug:**
[LH-FA-09](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
[LH-FA-37](../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung),
[LH-RB-12](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten),
[LH-FA-21](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[ADR-0132](0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 3, 6 und 7

**Schärft:** [SPEC-428](../../../spec/specification.md#spec-428--initialisierung-und-abschalten) Nr. 8,
[SPEC-446](../../../spec/specification.md#spec-446--datensätze-und-recordstore) Nr. 5,
[SPEC-279](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis) Nr. 1,
[SPEC-341](../../../spec/specification.md#spec-341--organisation-datierung-und-dienstidentitäten-ports-berechtigungen-audit-ereignisse-und-datensätze) Nr. 1 i),
[SPEC-076](../../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check),
[ARC-103](../../../spec/architecture.md#arc-103).

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Das Modulverzeichnis muss vollständig aus der tatsächlichen Datenhaltung stammen. Eine richtige
Typform eines empfangenen Erfolgswerts belegt den vollständigen Bestand und die tatsächliche
gebundene Komposition allein nicht. Der technische Vertrag koppelt daher die autoritativen Quellen
und die tatsächlichen Entscheidungen an vollständig gebildete Nachweise. Die bisherige
Fachsemantik von Modulregistrierung, Initialisierung, Löschbindung, Austragen und verlangten Ports gilt.

## Entscheidung

1. Ein generischer, dedizierter `InstallationManifestStore` besitzt den Zugriff auf das installationsweite
   Modulverzeichnis und dessen Sperrressource. Er verwendet einen gemeinsamen Transaktionssperrpunkt
   für alle lesenden, registrierenden und austragenden Verzeichnisoperationen. Eine bestätigte vollständige
   Verzeichnislesung zählt und liest in derselben stabilen Transaktion alle Einträge über dieselbe
   unbeschränkte installationsweite Abfrage. Sie prüft eindeutige Schlüssel, Cursorfortschritt und
   vollständige Kardinalität. Der Beleg gehört allein zu der aktiven Transaktion und wird intern vor ihrem
   Ende verwendet. Eine Diagnose oder
   Registrierung wird außerhalb der Transaktion erst nach bestätigtem Rücklauf freigegeben.
2. Die aktuelle Komposition bildet einen verbindlichen Artefakt-/Teilnehmer-/Layoutwert aus den tatsächlichen
   Schemaressourcen, Providerzuordnungen und registrierten Typen. Die registrierte Menge ist ein eigener
   autoritativer Bestand, einschließlich registrierter Module ohne aktuelle Bindung oder Datensätze.
   Der Kern bildet die fehlenden Module als exakte Mengendifferenz der beiden bestätigten Eingaben.
   Beim Wiederanwenden umfasst der gebundene Wert den erforderlichen tatsächlich gebundenen Teilnehmer;
   der Löschlauf benötigt jedes registrierte Modul. Nur die vollständige lesbare Bindung liefert den
   entsprechenden aktiven Nachweis. Die rein lesende Diagnose ist kein zukünftiger Wirkungsnachweis.
3. Registrierung schreibt den vollständigen deklarierten Modulbestand additiv und bestätigt in derselben
   Transaktion den tatsächlich gespeicherten Nachzustand. Die Komposition erhält ihren registrierten
   Freigabewert erst nach bestätigtem Commit. Die tatsächlichen nachfolgenden Startempfänger und die
   freizugebenden Driving Ports, Worker und Consumer gehören zu genau dieser registrierten Komposition.
   Sie erhalten ihre produktive Freigabe über diesen Wert.
4. Austragen verwendet den tatsächlichen Layoutwert des gebundenen Moduls. Seine geforderte Tabellendomäne
   folgt aus derselben Schemaressourcen- und Typanbieterableitung wie sein tatsächliches Schema, einschließlich
   aller abgeleiteten Objekt-, Relations-, Versions-, Formen- und Historientabellen. Jeder Adapter
   liefert je geforderter Tabelle beziehungsweise zugeordneter logischer Satzart die tatsächliche lesbare
   Leerheit, den beobachteten Bestand oder die Leseursache. Die vollständige Domäne und lesbare Leerheit aller
   Befunde sind Voraussetzungen des aktiven transaktionsgebundenen Nachweises. Die Entfernen-Operation
   übernimmt diesen Beleg für genau das Modul und die gesperrte Registry-Zeile in derselben Transaktion.
   Der spätere Vertrag über historische Eigentümer und laufende Schreiber bleibt eine weitergehende Zusage;
   diese Entscheidung ersetzt den dort geschuldeten Nachweis nicht durch die aktuelle Deklaration.
5. Aus der tatsächlichen Konfiguration entsteht die unveränderliche Soll-Verpflichtungsstruktur vor Auflösung
   der Instanzen. `requiredPorts()` projiziert genau diese Struktur, auch bei einer fehlenden Instanz. Der
   tatsächliche Start benutzt die erfolgreiche typisierte Bindungsform mit denselben Pflichten und wirklichen
   Instanzen. Die abschließende
   Tabelle in SPEC-341 Nr. 1 i) und die Fehlersemantik gelten weiterhin.
6. Die fachlich kleinen konstruktiven Mengen- und Resultatoperationen werden in einer geschlossenen,
   maschinell überprüfbaren Java-Form gefasst. Private Erzeuger, kanonische unveränderliche Eingabewerte,
   exakt attribuierte Standard-JDK-Symbole, disjunkte Resultatfabriken und der verbindliche tatsächliche
   Erzeuger-/Empfängerkreis bilden die Strukturzusage. Eine lokale Prüfung mit der Compiler-/Tree-API der
   gepinnten JDKs liest die tatsächlichen Quellen, Typbindungen und den vom Build verwendeten Klassenpfad.
   Sie prüft die geschlossene Form derjenigen Kernfunktionen, die die fachliche Mengeninklusion, Differenz,
   vollständige Befunddomäne, Resultatart und zugehörige Bindung konstruieren. Jede andere Struktur verletzt
   die jeweilige neue Fitness. Die fachliche endliche Prädikatstabelle und die Mengenbegründung gelten an
   diesen vollständig gebundenen Eingaben. Adapter-, Kompositions- und Speichersemantik bedürfen weiterhin
   eigener tatsächlich durchgeführter Vertrags- und Wirkungsprüfungen.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A – geltende Boolean- und Listenform | Bestehende produktive Träger | Separate Datenquelle und Entscheidung sind schwer gemeinsam konstruktiv zu sichern. |
| B – zusätzliche private Nachweistypen | Verbindliche Empfängerform | Der dynamische Inhalt und dessen Herkunft bleiben allein aus der Typform offen. |
| C – autoritative vollständige Quellen und geschlossene konstruktive Form | Verbindet beobachteten Bestand, fachliche Entscheidung und wirkliche Empfänger. | Benötigt neue Store-/Bindungsverträge und eine lokal geschlossene Compiler-Fitness. |

## Konsequenzen

- Der gemeinsame Verzeichnissperrpunkt schützt die vollständige Lesung gegenüber den tatsächlichen
  Verzeichniswritern. Er wird innerhalb der Registry-Operation vor der individuellen Modulzeile gehalten.
  Die vorgelagerten Sperren tatsächlicher späterer Löschlauftransaktionen und die getrennte Modulbindung
  folgen ihrer jeweils maßgeblichen Spezifikation. Externe Ablageoperationen finden außerhalb des gehaltenen
  Datenhaltungstransaktionsbezugs statt.
- Der Storevertrag für das Modulverzeichnis wird in PostgreSQL und Memory gebunden und verifiziert. Die
  generischen Portverträge sind für die reservierten Verzeichnisressourcen nicht operabel. DDL und
  Schema-/Portinventare werden nachgezogen. Das Framework führt beim Austragen kein DDL aus.
- Die fachliche Semantik des Verzeichnisses und der tatsächlichen Quellen benötigt vollständige reguläre
  Beobachtungen an den Produktionspfaden. Das stärkere technische Prüfangebot ist auf seine tatsächliche
  geschlossene Form begrenzt. Die sechs ausdrücklichen bisherigen Bindungs-/Registrierungs-/Austrage-/
  Port-Fitness-Bedingungen bleiben verbindlich, bis die konkrete stärkere technische Aussage für jede
  betroffene Fehlerklasse tatsächlich nachgewiesen und gemeinsam geprüft wurde. Die gegebenenfalls danach
  erforderliche präzise Teilablösung einer bisherigen Fitness trifft eine eigene ausdrückliche Entscheidung.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| Lokale JDK-Strukturprüfung | Prüft die tatsächliche geschlossene Quell-/Symbol-/API-Form und die vorgeschriebenen Erzeuger-/Empfängergrenzen für vollständige Quellenwerte und Wirkung. Rot an bewusst strukturell unzulässigen neutralen Compiler-/Quellfixtures, grün am unveränderten tatsächlichen Kern. | `make test` |
| Fachlicher endlicher Regelvertrag | Vollständige elementweise Mitgliedschafts-, Resultat- und Portvariantentabelle gegenüber der unabhängigen normativen Tabelle; geschlossene Mengenoperationen und vollständige Domänen. Tatsächlicher Strukturzusammenschluss und normale Fachfälle sind Beleggegenstand. | `make test` |
| Installations-Storevertrag | Stabile vollständige installationsweite Lesung, gemeinsamer Writer-/Lesersperrpunkt, Kardinalität und Cursorende, eindeutige Identitäten, bestätigter Commit, reale Fehlerpfade ohne Freigabe. | `make contract-test` |
| Adapter- und Modulkompositionsprüfung | Reales vollständiges Verzeichnis einschließlich leerer Module, echte Commit-/Startfolge, vollständige Tabellenlesefakten der tatsächlichen Layoutquelle, reguläre Bindungs-/Abweisungs-/Austragungs- und Portfälle. | `make test`, `make integration-test` |
| Reguläre Durchstichabnahme | Produktive Initialisierung und Bindung an die legitimen Kompositionsfälle, reale Persistenzbeobachtungen und die vereinbarten Abschlussdurchstiche. | `make e2e-embedded`, `make keycloak-e2e-embedded` |

## Re-Evaluierungs-Trigger

Ein tatsächlicher Aufrufer verwendet die reservierten Verzeichnisressourcen außerhalb des autoritativen
Ports, ein Schema-/Adapterpfad kann seine vollständige Layoutquelle nicht nachweisen, eine Teilnehmerbindung
führt eine zweite Pflichtportdeklaration oder eine zusätzliche Kernoperation geht über die geprüfte geschlossene
Struktur hinaus.

## Geschichte

| Datum | Ereignis | Verweis |
| --- | --- | --- |
