# ADR-0067: Port-Module und Domain-Modelle in Kern und Anwendungsschicht

**Status:** Proposed

**Datum:** 2026-12-01

**Autor:** Claude Code

**Bezug:**
[`LH-QA-04`](../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
[`LH-QA-15`](../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
[`LH-FA-16`](../../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom),
[`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[ADR-0001](0001-hexagonale-kotlin-module.md), [ADR-0008](0008-generischer-framework-kern.md)

**Schärft:** [`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis),
[`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures),
[`SPEC-107`](../../../spec/specification.md#spec-107--blf-modulmatrix),
[`SPEC-110`](../../../spec/specification.md#spec-110--iam-artefaktmatrix),
[`SPEC-100`](../../../spec/specification.md#spec-100--iam-modulgrenzen),
[`SPEC-093`](../../../spec/specification.md#spec-093--provisioning-port-und-mapping),
[`SPEC-119`](../../../spec/specification.md#spec-119--resilienz--provisionierungszustands--und-ausführungsgrenzen),
[`SPEC-358`](../../../spec/specification.md#spec-358--port-der-führenden-quelle-und-csv-adapter),
[`SPEC-450`](../../../spec/specification.md#spec-450--port-provisioningtarget-operationen-und-datentypen),
[`SPEC-501`](../../../spec/specification.md#spec-501--ldap-verweise-auf-ehemalige-konten-finden-und-entfernen),
[`ARC-049`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-061`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-094`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-112`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-113`](../../../spec/architecture.md#1-komponenten-übersicht),
[Sicht §Hexagonale Struktur](../../../spec/architecture.md#hexagonale-struktur--abbildung-von-lh-qa-04)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR).

---

## Kontext

[`LH-QA-04`](../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung)
verlangt explizite Driving und Driven Ports und eine prüfbare Abhängigkeitsrichtung,
[`LH-QA-15`](../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene) dokumentierte Modulgrenzen ohne
Zyklen, [`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) öffentliche,
versionierte Ports mit Vertragsfällen. [ADR-0001](0001-hexagonale-kotlin-module.md) entscheidet die hexagonale
Schichtung mit Gradle-Modulgrenzen und eine Hauptrolle je Modul und überlässt die Regelliste `HEX-01` bis `HEX-06`
der Spezifikation ([`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis));
[ADR-0008](0008-generischer-framework-kern.md) entscheidet, dass der Kern seine Konzepte über die Ports in `blf-api`
bereitstellt und von keinem IAM-Modul abhängt. Keine der beiden sagt, **in welchem Modul innerhalb von Kern und
Anwendungsschicht** ein Port deklariert ist und wo das Domain-Modell der IAM-Module liegt.

Bis zu dieser ADR lag ein Port im Modul seiner Fachlichkeit: `IdentitySource` in `open-iam-identity`,
`ProvisioningTarget` und `TargetReferences` in `open-iam-provisioning`. Daraus folgte:

- Die Quell-Adapter hingen an `open-iam-identity`, die Connectoren an `open-iam-provisioning` — ein Driven Adapter sah
  zur Compile-Zeit die Anwendungsfälle eines Fachmoduls, nicht nur dessen Port.
- `HEX-05` brauchte eine Ausnahme je Port („`ProvisioningTarget` liegt in `open-iam-provisioning`“); welches Modul
  einen Port deklarieren darf, war nur mit Wissen über seine Fachlichkeit entscheidbar.
- Datensätze, die mehrere Fachmodule lesen, hatten keinen gemeinsamen Ort ohne Kante zwischen Fachmodulen: Die
  Provisionierung liest Zustand und Grund aus dem Lebenszyklus der Identität
  ([`SPEC-110`](../../../spec/specification.md#spec-110--iam-artefaktmatrix): `open-iam-provisioning` hängt nicht von
  `open-iam-identity` ab).

Ein früherer Entwurf mit eigenen Port-Modulen je Richtung (`blf-ports-*`, `open-iam-ports-*`) blieb unumgesetzt, weil
er `blf-api` als Port-Modul des Kerns ablöst und damit [ADR-0008](0008-generischer-framework-kern.md) (Accepted)
widerspricht.

Annahmen: Die Komposition ist die einzige Stelle, die Ports und Adapter beider Seiten kennt
([`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis) Nr. 1); alle Artefakte
erscheinen in jedem Release gemeinsam
([ADR-0012](0012-maven-modularisierung-bom-versionierung.md) Nr. 1 und 3), eine Änderung eines Port-Moduls zwingt
also kein Artefakt in ein Release, in das es nicht ohnehin kommt.

## Entscheidung

Wir wählen **je ein Port-Modul und ein Domain-Modell für Kern und Anwendungsschicht: `blf-api` und `open-iam-api`
deklarieren alle Driving und Driven Ports, `blf-model` und das neue `open-iam-domain` tragen die Domain-Modelle;
Verträge zwischen Modulen der Anwendungsschicht, die keine solchen Ports sind, bleiben beim bereitstellenden Modul**.

1. **Port-Module.** `blf-api` (Kern) und `open-iam-api` (IAM-Module) deklarieren jeden Driving und Driven Port nach
   [`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis) Nr. 1 samt den Typen seiner
   Signaturen; ein anderes Modul deklariert keinen solchen Port (`HEX-05`, `ARCH-NEG-17`). Damit liegen
   `IdentitySource`, `ProvisioningTarget` und `TargetReferences` in `open-iam-api`; die Fachmodule `open-iam-identity`
   und `open-iam-provisioning` nutzen sie, und Zustandsmaschine und Anwendungsfälle bleiben dort. Beide Port-Module
   liegen in Verzeichnissen `ports/` (`blf/ports/`, `iam/ports/`). `blf-api` bleibt das Port-Modul des Kerns, das
   [ADR-0008](0008-generischer-framework-kern.md) nennt.
2. **Domain-Modelle.** `blf-model` (Kern) und `open-iam-domain` (IAM-Module) deklarieren keinen Port und setzen keinen
   Anwendungsfall um. `open-iam-domain` hängt allein von `blf-model` und `blf-api` ab; es hält Datensätze und
   Fachregeln, die mehrere Fachmodule lesen. Besitz und Schreiben eines Datensatzes bleiben beim Fachmodul, auch wenn
   sein Typ im Domain-Modell steht.
3. **Geltungsbereich von `HEX-05`.** Die Regel gilt für Driving und Driven Ports, also für die Grenze des Hexagons.
   Ein Vertrag zwischen Modulen der Anwendungsschicht, der kein solcher Port ist (etwa `AssignmentGate` und
   `AccessGate`), liegt in einem Port-Modul oder im Modul, das ihn bereitstellt; in keinem Fall in einem Adaptermodul.
4. **Adapter.** Ein Driven Adapter der IAM-Module hängt an `open-iam-api` (Quell-Adapter zusätzlich an `blf-api`),
   nicht an einem Fachmodul.
5. **Rollen.** Port-Modul und Domain-Modell sind keine neuen Hauptrollen: `blf-api` und `blf-model` gehören zur Rolle
   Kern, `open-iam-api` und `open-iam-domain` zur Rolle Anwendungsschicht
   ([`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis) Nr. 2). Die Teilentscheidung
   „Rolle je Modul“ aus [ADR-0001](0001-hexagonale-kotlin-module.md) gilt unverändert; kein Modul erhält eine zweite
   Rolle.
6. **Lesart älterer ADRs.** Der Begriff „IAM-Domänenmodul“ in ADRs vor dieser meint die IAM-Module der
   Anwendungsschicht (die Zeile „Anwendungsschicht der IAM-Module“ in
   [`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis) Nr. 2), einschließlich
   `open-iam-api` und `open-iam-domain`, nicht allein das Domain-Modell `open-iam-domain`. Verbote, die dort für
   „IAM-Domänenmodule“ stehen, gelten für alle diese Module.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Nichts tun: Port im Fachmodul seiner Fachlichkeit, kein IAM-Domain-Modell | Kein Umbau; Port und Anwendungsfall liegen beieinander | Quell-Adapter und Connectoren sehen zur Compile-Zeit die Anwendungsfälle eines Fachmoduls; `HEX-05` braucht eine Ausnahme je Port und ist nicht je Modul prüfbar; ein Datensatz, den zwei Fachmodule lesen (Lebenszyklus für die Provisionierung), braucht eine Kante zwischen Fachmodulen oder eine Kopie |
| B — Eigene Port-Module je Richtung (`blf-ports-*`, `open-iam-ports-*`) neben `blf-api` | Feinster Schnitt: ein Driven Adapter sieht nur Driven Ports | `blf-api` wäre nicht mehr das Port-Modul des Kerns und widerspräche [ADR-0008](0008-generischer-framework-kern.md) (Accepted, Folge-ADR nötig); Typen, die Driving und Driven Ports teilen (Mandantenkontext, Verträge nach `SPEC-440`), brauchen ein drittes Modul; jedes weitere Artefakt braucht API-Dokumentation und Release-Gates ([ADR-0012](0012-maven-modularisierung-bom-versionierung.md) Nr. 3) |
| C — Wie gewählt, aber auch jeder Vertrag zwischen Modulen der Anwendungsschicht im Port-Modul (`HEX-05` ohne Ausnahme) | Eine Regel ohne Abgrenzung; der Ort jeder Schnittstelle ist allein am Modul prüfbar | Verträge wie `AssignmentGate` und `AccessGate` sind keine Grenze des Hexagons, würden aber öffentlich und versioniert mit Vertragsfällen ([`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis) Nr. 1, Begriff Port) und ABI-Prüfung; jede interne Änderung zwischen Fachmodulen würde zur Änderung der öffentlichen API |
| D — Wie gewählt, aber ohne `open-iam-domain`: Domain-Typen der IAM-Module in `open-iam-api` | Ein Artefakt weniger | Das Port-Modul trüge Fachregeln (etwa den Anfangszustand des Lebenszyklus), und jeder Adapter sähe sie; die Trennung, die im Kern `blf-api` und `blf-model` halten, gälte für die IAM-Module nicht |
| **E — Port-Module `blf-api` und `open-iam-api`, Domain-Modelle `blf-model` und `open-iam-domain`, `HEX-05` für Driving und Driven Ports (gewählt)** | Adapter hängen allein an Port-Modulen; der Ort eines Ports ist je Modul prüfbar, ohne Ausnahme je Port; `blf-api` bleibt Port-Modul im Sinn von [ADR-0008](0008-generischer-framework-kern.md); ein gemeinsamer Datensatz der Fachmodule hat einen Ort ohne Kante zwischen ihnen; Kern und IAM sind gleich geschnitten | `open-iam-api` wächst mit jedem IAM-Port, ein Connector sieht zur Compile-Zeit alle IAM-Ports, nicht nur `ProvisioningTarget`; ein neues Artefakt `open-iam-domain`; ob eine Schnittstelle ein Port oder ein Vertrag zwischen Fachmodulen ist, entscheidet die Aufzählung in [`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis) Nr. 1 |

## Konsequenzen

- Positiv: Ein Driven Adapter der IAM-Module bindet kein Fachmodul ein; Anwendungsfälle und ihre Abhängigkeiten
  gelangen nicht in seinen Classpath.
- Positiv: `HEX-05` ist je Modul prüfbar — eine Port-Deklaration außerhalb von `blf-api` und `open-iam-api` ist ein
  Befund, ohne dass die Prüfung die Fachlichkeit eines Ports kennt.
- Positiv: Keine Accepted-ADR wird inhaltlich berührt: [ADR-0001](0001-hexagonale-kotlin-module.md) (Hauptrolle je
  Modul) und [ADR-0008](0008-generischer-framework-kern.md) (Ports in `blf-api`, kein IAM im Kern) gelten unverändert,
  [ADR-0012](0012-maven-modularisierung-bom-versionierung.md) legt die Artefaktzahl nicht fest (dort Nr. 3).
- Negativ: `open-iam-api` ist für alle IAM-Ports ein Artefakt; eine Signaturänderung eines Ports ändert die
  öffentliche API dieses Artefakts für jeden Verbraucher, auch für Adapter anderer Ports. Unter dem gemeinsamen
  Release-Train ist das ein ABI-Befund mehr, kein zusätzliches Release.
- Negativ: Dass ein Connector allein `ProvisioningTarget` und veröffentlichte Ports nutzt (`HEX-04`), begrenzt die
  Projektkante nicht mehr auf einen Port; das hält die Importprüfung des `architecture-check`, bis dahin das Review.
- Negativ: Ein neuer Port, der nicht in die Aufzählung von
  [`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis) Nr. 1 eingetragen wird und
  in einem Fachmodul liegt, gilt der Prüfung als Vertrag zwischen Fachmodulen. Akzeptiert: Ein Adapter kann ihn nicht
  implementieren, ohne eine Projektkante zu einem Fachmodul zu bekommen, und diese Kante ist nach
  [`SPEC-110`](../../../spec/specification.md#spec-110--iam-artefaktmatrix) verboten und im Build sichtbar.
- Negativ: Ältere ADRs führen den Begriff „IAM-Domänenmodul“ weiter; Nr. 6 legt die Lesart fest. Akzeptiert, weil
  Accepted-ADRs nicht nachgebessert werden und der Begriff in jeder von ihnen dieselbe Modulmenge meint.
- Folgepflicht: Die Kante `open-iam-domain` → allein `blf-model` und `blf-api` und der Satz „ein Domain-Modell
  deklariert keinen Port“ brauchen eine Regel-ID und eine Negativfixture in der Spezifikation
  ([`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis) Nr. 3 und 4,
  [`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures)), die Kante eines Driven
  Adapters der IAM-Module zu einem Fachmodul (`HEX-04`) eine Negativfixture; erst dann prüft sie
  `make architecture-check`. Bis dahin halten die Projektkanten in `build.gradle.kts` und das Review sie.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Hexagon-Regeln je Modul (Regeln: [`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis); Werkzeugklassen: [ADR-0014](0014-solid-und-architecture-fitness-functions.md)) | Ein Driving oder Driven Port außerhalb von `blf-api` und `open-iam-api` ist ein Befund `HEX-05` (`ARCH-NEG-17`, [`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures)) | `make architecture-check` |
| Gradle-Projektgraph (Kanten: [`SPEC-110`](../../../spec/specification.md#spec-110--iam-artefaktmatrix); Negativfixture offen, siehe Folgepflicht) | Ein Driven Adapter der IAM-Module hat eine Projektkante zu einem Fachmodul statt allein zu Port-Modulen: Befund `HEX-04` | `make architecture-check` |
| Gradle-Projektgraph (Regel-ID offen, siehe Folgepflicht) | `open-iam-domain` hat eine Projektkante außer zu `blf-model` und `blf-api` | `make architecture-check` |
| Compiler (heute) | Was ein Modul weder direkt noch über eine `api`-Kante als Projektkante erreicht, kann es nicht importieren; die Kanten stehen je Modul in `build.gradle.kts` und ändern sich nur sichtbar im Diff | `make test` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- ein Port in seiner Signatur einen Typ braucht, der zugleich Fachregel eines Domain-Modells ist, sodass er entweder
  doppelt geführt oder das Domain-Modell zur Abhängigkeit eines Port-Moduls würde (Messgröße: ein Fall);
- `open-iam-domain` eine Kante zu einem weiteren Modul als `blf-model` und `blf-api` braucht;
- die Verträge zwischen Modulen der Anwendungsschicht, die nach Nr. 3 beim bereitstellenden Modul liegen, von einem
  Adapter implementiert oder aufgerufen werden sollen;
- der ABI-Vergleich von `open-iam-api`
  ([`SPEC-063`](../../../spec/specification.md#spec-063--abi--und-versionierungsvertrag)) in zwei aufeinanderfolgenden
  Releases einen Bruch meldet, der allein einen Port betrifft, den nur ein Adapter nutzt — dann ist ein eigenes
  Port-Modul für diesen Port zu erwägen.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-01 | Proposed | — |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
