# ADR-0019: Web-Framework der Referenzanwendung

**Status:** Proposed

**Datum:** 2026-11-28

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
[`LH-FA-27`](../../../spec/lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-weitere-kompositionen),
[`LH-QA-04`](../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
[`LH-QA-09`](../../../spec/lastenheft.md#lh-qa-09--betrieb-in-einem-jvm-prozess-ohne-verteilte-infrastruktur),
[`LH-QA-15`](../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
[`LH-QA-25`](../../../spec/lastenheft.md#lh-qa-25--wartbarkeit-library-first-minimale-laufzeitkopplung),
[ADR-0014](0014-solid-und-architecture-fitness-functions.md),
[ADR-0016](0016-identity-provider-und-provisioning-connector-integration.md),
[ADR-0056](0056-ausdrueckliche-initialisierung-und-integrationen.md)

**Schärft:** [`ARC-007`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-047`](../../../spec/architecture.md#arc-047--weitere-komposition-der-referenzanwendung),
[`SPEC-017`](../../../spec/specification.md#6-externe-verträge),
[`SPEC-018`](../../../spec/specification.md#6-externe-verträge),
[`SPEC-019`](../../../spec/specification.md#6-externe-verträge),
[`SPEC-061`](../../../spec/specification.md#spec-061--modul-abhängigkeitsregeln),
[`SPEC-076`](../../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check),
[`SPEC-129`](../../../spec/specification.md#spec-129--transportabbildung-der-fehlercodes),
[`SPEC-187`](../../../spec/specification.md#spec-187--referenzbestückung-der-referenzanwendung),
[`SPEC-298`](../../../spec/specification.md#spec-298--produktbindung-der-adapter-und-bestückung-weiterer-kompositionen),
[`SPEC-107`](../../../spec/specification.md#spec-107--blf-modulmatrix)

## Kontext

[`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) verlangt eine
monolithische Referenzanwendung, in der die Kern-Abnahmetests laufen, und
[`LH-FA-27`](../../../spec/lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-weitere-kompositionen) dieselben
IAM-Anwendungsfälle über weitere Kompositionen. Die Komposition bildet die Anwendung; beide Kompositionen der
Referenzanwendung brauchen einen REST-Driving-Adapter mit den Verträgen
[`SPEC-017`](../../../spec/specification.md#6-externe-verträge) bis
[`SPEC-019`](../../../spec/specification.md#6-externe-verträge) und der Transportabbildung der Fehlercodes
([`SPEC-129`](../../../spec/specification.md#spec-129--transportabbildung-der-fehlercodes)); die
kompositionsübergreifende E2E
([`SPEC-088`](../../../spec/specification.md#spec-088--ci-stufen-make-targets-und-exit-codes)) starten sie als echten
Dienst. Zugleich hält
[`LH-QA-04`](../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung)
Frameworks aus Domain und Application heraus,
[`LH-QA-15`](../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene) und
[`LH-QA-25`](../../../spec/lastenheft.md#lh-qa-25--wartbarkeit-library-first-minimale-laufzeitkopplung) aus Kern und
Library-Modulen; der Betrieb in einem JVM-Prozess setzt kein Web-Framework voraus
([`LH-QA-09`](../../../spec/lastenheft.md#lh-qa-09--betrieb-in-einem-jvm-prozess-ohne-verteilte-infrastruktur)).

Entscheidungsdruck: Die Referenzanwendung braucht genau ein Web-Framework, damit die E2E-Läufe gegen eine
reproduzierbare Komposition laufen und der Fehlercode-Abbildung ein einziger Adapter entspricht. Die Wahl darf weder den
Kern noch eine Komposition einer Anwendung binden, und das Framework schreibt kein Web-Framework vor.

## Entscheidung

Wir wählen **Ktor als Web-Framework beider Kompositionen der Referenzanwendung,
beschränkt auf Driving-Adapter und Bootstrap**
([`SPEC-187`](../../../spec/specification.md#spec-187--referenzbestückung-der-referenzanwendung) Nr. 1,
[`SPEC-298`](../../../spec/specification.md#spec-298--produktbindung-der-adapter-und-bestückung-weiterer-kompositionen)
Nr. 1).

1. **Ort.** Ktor steht ausschließlich im REST-Driving-Adapter und im Bootstrap der Referenzanwendung, kein Modul des
   Frameworks hängt davon ab. Kern, IAM-Domänenmodule und Application-Schicht importieren kein `io.ktor`
   ([`SPEC-061`](../../../spec/specification.md#spec-061--modul-abhängigkeitsregeln),
   [`SPEC-076`](../../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check)); die
   veröffentlichten Framework-Module für den Betrieb in einem JVM-Prozess lösen es nicht auf. In der Basiskomposition
   läuft der Adapter in der JVM des Dienstes. Der E2E-Runner spricht ihn von außen über das Netz an
   ([`SPEC-283`](../../../spec/specification.md#spec-283--funktionsnachweis-durch-die-referenzanwendung) Nr. 2).
2. **Vertrag.** Der REST-Vertrag ([`SPEC-017`](../../../spec/specification.md#6-externe-verträge) bis
   [`SPEC-019`](../../../spec/specification.md#6-externe-verträge),
   [`SPEC-129`](../../../spec/specification.md#spec-129--transportabbildung-der-fehlercodes)) wird im Adapter der
   Referenzanwendung auf Ktor abgebildet; die Fehlercodes bleiben transportfrei im Kern.
3. **Token-Prüfung.** Die Validierung der Access Tokens bleibt im generischen OIDC-Adapter ohne Framework-Bindung
   ([ADR-0016](./0016-identity-provider-und-provisioning-connector-integration.md)); Ktor reicht den verifizierten
   Sicherheitskontext an den Use Case weiter und ist selbst keine Vertrauensgrenze.
4. **Andere Web-Frameworks.** Das Framework schreibt Ktor nicht vor; für Spring Boot und für Micronaut liefert das
   Framework je eine Integration ([ADR-0056](0056-ausdrueckliche-initialisierung-und-integrationen.md)), die nur
   einbindet, wer das Anwendungsframework nutzt, und die kein Web-Framework ist; die Referenzanwendung bindet keine
   ([`SPEC-187`](../../../spec/specification.md#spec-187--referenzbestückung-der-referenzanwendung) Nr. 11,
   [`SPEC-107`](../../../spec/specification.md#spec-107--blf-modulmatrix)); weder sie noch Ktor sind Pflicht des
   Frameworks, und jede Anwendung wählt ihr Web-Framework selbst.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Nichts festlegen: Referenzanwendung ohne REST-Adapter, er entsteht außerhalb des Projekts | Keine Web-Framework-Abhängigkeit und keine zusätzliche Angriffsfläche im Projekt | [`SPEC-129`](../../../spec/specification.md#spec-129--transportabbildung-der-fehlercodes) und die kompositionsübergreifende E2E ([`SPEC-088`](../../../spec/specification.md#spec-088--ci-stufen-make-targets-und-exit-codes)) setzen einen echten REST-Dienst voraus; ohne Referenzadapter bliebe die Fehlercode-Abbildung ungeprüft, und sie entstünde in jeder Anwendung anders |
| B — Spring Boot, ebenso auf Driving-Adapter und Bootstrap beschränkt | Größte Verbreitung, vorhandene Betriebs- und Sicherheitserweiterungen, den meisten Entwicklern vertraut; die Beschränkung auf Adapter und Bootstrap ließe sich wie bei D durchsetzen | Die transitive Abhängigkeitsmenge ist größer und belastet SBOM und Scan ([`SPEC-067`](../../../spec/specification.md#spec-067--sbom-manifest-und-artefaktzuordnung), [`SPEC-070`](../../../spec/specification.md#spec-070--vulnerability-license-policy)); Auto-Konfiguration und Klassenpfad-Scanning machen die Verdrahtung der Referenzkomposition weniger explizit, obwohl sie Entwicklern von Anwendungen als Vorlage dient; die Unterschiede sind graduell, die Wahl von D ist insofern eine Präferenz |
| C — Micronaut oder Quarkus | Compile-Time-Verdrahtung, kurze Startzeit, kleine Laufzeit | Java-first-Frameworks mit Kotlin-Unterstützung und eigener Build-Erweiterung (Codegenerierung bzw. Augmentation) als zusätzlicher Build-Stufe; deren Einfluss auf Architekturprüfung und ABI-Diff ([`SPEC-079`](../../../spec/specification.md#spec-079--api-abi-kompatibilitätsvertrag)) wäre zu belegen, bevor sie die Gates tragen; die Wahl von D ist auch hier eine Präferenz für das Kotlin-native, ohne Codegenerierung auskommende Framework |
| **D — Ktor, beschränkt auf Adapter und Bootstrap** | In Kotlin geschrieben, konfiguriert ohne Klassenpfad-Scanning, modular mit kleiner Abhängigkeitsmenge | Kleineres Betriebs-Ökosystem als Spring; Verdrahtung (Konfiguration, Health, Metriken) ist selbst zu leisten; für Spring ist ein REST-Adapter über dieselben Driving Ports eigens zu bauen |

Die Eigenschaften der Produkte in dieser Tabelle (Ktor, Spring Boot, Micronaut, Quarkus) sind Annahmen ohne abgelegte
Fundstelle.

## Konsequenzen

- Positiv: Der REST-Adapter ist klein und in der Referenzanwendung gekapselt; Fehlercode-Abbildung und REST-Verträge
  haben genau eine Referenzimplementierung
  ([`SPEC-129`](../../../spec/specification.md#spec-129--transportabbildung-der-fehlercodes)).
- Positiv: Spring Boot bleibt in einer Anwendung möglich, ohne dass die Referenz es voraussetzt.
- Negativ: Wer Spring einsetzt, nutzt den Referenzadapter nicht und muss die Abbildung nach
  [`SPEC-129`](../../../spec/specification.md#spec-129--transportabbildung-der-fehlercodes) selbst erfüllen; die
  Port-Contract-Fixtures ([`SPEC-078`](../../../spec/specification.md#spec-078--port-contract-fixture)) sind sein
  Maßstab.
- Negativ: Ktor und seine Plugins sind Abhängigkeiten der Referenzanwendung und gehen in SBOM und Schwachstellen-Scan
  des Release ein
  ([`SPEC-067`](../../../spec/specification.md#spec-067--sbom-manifest-und-artefaktzuordnung),
  [`SPEC-070`](../../../spec/specification.md#spec-070--vulnerability-license-policy)).
- Folgepflicht: Die Ktor-Version wird in der Toolkonfiguration gepinnt; `io.ktor` steht in der Verbotsliste des Kerns
  neben Spring und Kafka ([`SPEC-061`](../../../spec/specification.md#spec-061--modul-abhängigkeitsregeln),
  [`SPEC-076`](../../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check)).

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Architekturtest (Werkzeugklassen: [ADR-0014](./0014-solid-und-architecture-fitness-functions.md)) | Kein Modul des Frameworks, also weder kernnahe Module noch IAM-Domänenmodule noch die Application-Schicht, importiert `io.ktor`; es steht nur in der Referenzanwendung ([`SPEC-061`](../../../spec/specification.md#spec-061--modul-abhängigkeitsregeln), [`SPEC-076`](../../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check), [`SPEC-187`](../../../spec/specification.md#spec-187--referenzbestückung-der-referenzanwendung) Nr. 1) | `make architecture-check` |
| Consumer-Smoke | Der aufgelöste Abhängigkeitsbaum der veröffentlichten Framework-Artefakte einer Komposition in einem JVM-Prozess enthält kein Ktor ([`SPEC-064`](../../../spec/specification.md#spec-064--isolierte-verbraucher--und-conformance-tests)) | `make consumer-smoke` |
| E2E | `E2E-006` über den REST-Adapter: `ACCESS_DENIED` wird als 403 geliefert, nie als 409 ([`SPEC-085`](../../../spec/specification.md#spec-085--verbindlicher-framework-e2e-katalog), [`SPEC-129`](../../../spec/specification.md#spec-129--transportabbildung-der-fehlercodes)) | `make e2e-distributed` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- `make architecture-check` eine Ausnahme
  ([`SPEC-080`](../../../spec/specification.md#spec-080--architektur-ausnahmevertrag)) für `io.ktor` in einem Modul
  des Frameworks verlangt (Messgröße: eine Ausnahme);
- ein Ktor-Typ in der öffentlichen API eines veröffentlichten Framework-Artefakts erscheint und der ABI-Diff
  ([`SPEC-079`](../../../spec/specification.md#spec-079--api-abi-kompatibilitätsvertrag)) ihn meldet;
- der Schwachstellen-Scan ([`SPEC-070`](../../../spec/specification.md#spec-070--vulnerability-license-policy))
  für die gepinnte Ktor-Version
  einen kritischen Befund ohne verfügbare Korrektur meldet, der über die Gültigkeit seiner Ausnahme
  ([`SPEC-071`](../../../spec/specification.md#spec-071--ausnahme--und-risikoakzeptanzvertrag)) hinaus offen bleibt;
- ein Driving-Adapter-Kanal nach
  [`SPEC-034`](../../../spec/specification.md#spec-034--externe-commands-über-driving-adapter) (etwa
  gRPC) von Ktor nicht getragen wird.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-22 | Proposed | — |
