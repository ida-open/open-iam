# ADR-0092: Testkit der IAM-Ports als eigenes Modul `open-iam-testing`

**Status:** Accepted

**Datum:** 2026-12-03

**Autor:** Claude Code (Architect, w1)

**Bezug:**
[`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[`LH-FA-16`](../../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom),
[`LH-FA-17`](../../../spec/lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases),
[`LH-QA-04`](../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
[`LH-QA-15`](../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
[ADR-0067](0067-port-module-und-domain-modelle.md),
[ADR-0068](0068-rollen-der-schichten-und-regel-id-im-architecture-check.md),
[ADR-0069](0069-a-check-allein-als-architektur-pruefer.md),
[ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md)

**Schärft:**
[`SPEC-107`](../../../spec/specification.md#spec-107--blf-modulmatrix),
[`SPEC-110`](../../../spec/specification.md#spec-110--iam-artefaktmatrix),
[`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis),
[`SPEC-299`](../../../spec/specification.md#spec-299--eigener-adapter-zugang-zu-ports-vertragsfällen-und-hilfsartefakten),
[`SPEC-076`](../../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check),
[`SPEC-307`](../../../spec/specification.md#spec-307--nachweis-je-baustein)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR).

---

## Kontext

[`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) verlangt für jeden Port,
Driving wie Driven, Vertragsfälle als Testkit, die ein Anwender gegen einen eigenen Adapter laufen lässt. Die Ports der
IAM-Module (`ProvisioningTarget`, `TargetReferences`, `IdentitySource`, die Use-Case-Ports) liegen in `open-iam-api`
([ADR-0067](0067-port-module-und-domain-modelle.md)); ihre Fälle (`TGT-CT`, `REF-CT`, `SRC-CT`, die Isolationsfälle
`ISO-08` und `ISO-09` für Driving Adapter der IAM-Ports) brauchen deren Typen zur Übersetzungszeit. Die
Spezifikation legt das Testkit bisher auf ein Modul, `blf-testing`, mit „Port-Contract-Fixtures aller Ports“
([`SPEC-107`](../../../spec/specification.md#spec-107--blf-modulmatrix),
[`SPEC-299`](../../../spec/specification.md#spec-299--eigener-adapter-zugang-zu-ports-vertragsfällen-und-hilfsartefakten)
Nr. 2). `blf-testing` darf `open-iam-api` aber nicht erreichen: Die Allowlist seiner Build-Datei kennt allein die
Kanten zum Kern (`shape-unlisted`), und ein Import aus dem IAM-Port-Paket ist eine Kante der Schicht Werkzeug zur
Schicht `iam-port`, die `.a-check.yml` nicht führt (`wrong-direction`). Beides ist gewollt: Eine Kante dort lockerte
eine Architekturregel (`AGENTS.md` §3.6) und braucht eine ADR.

Warum die Kante mehr ist als eine Zeile: BLF und IAM werden getrennt versioniert und über getrennte BOMs verwaltet
([`LH-FA-17`](../../../spec/lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases),
[`SPEC-060`](../../../spec/specification.md#spec-060--bom-inhalt-und-auflösungsregeln)); `blf-bom` führt allein
BLF-Artefakte. Ein Anwender, der nur den BLF-Kern nutzt, bindet `blf-testing`
([`LH-FA-16`](../../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom) b): optional); hinge das Modul
an `open-iam-api`, zöge er ein Artefakt der IAM-Linie ohne Version aus `blf-bom` herein.

Annahmen: Das Lastenheft nennt „das Testkit“ ohne Zahl von Artefakten und legt Zuschnitt, Zahl und Namen der
Funktionsartefakte als technische Festlegung des Projekts fest
([`LH-FA-16`](../../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom) c)); „das Testkit“ ist darum
die Menge der Werkzeug-Module, nicht ein Modul. Die Fälle der IAM-Ports brauchen von `blf-testing` den Bericht
(`ContractReport`), die Sperren und die Hilfen der Fälle; sie brauchen keinen IAM-Fachmodul-Code.

## Entscheidung

Wir wählen **ein eigenes Testkit-Modul `open-iam-testing` für die Ports von `open-iam-api`, das `blf-testing`
verwendet; `blf-testing` bleibt frei von jeder IAM-Kante** (Option E):

1. **Modul.** `open-iam-testing` (Verzeichnis `iam/testing/open-iam-testing`, Modulpaket
   `io.github.pt9912.openiam.iam.testing`) ist ein Artefakt der IAM-Linie in `open-iam-bom`, Rolle Werkzeug außerhalb
   des Hexagons, kein Adapter, keine Pflichtabhängigkeit. Es trägt die Port-Contract-Fixtures und Contract-Szenarien
   aller Ports in `open-iam-api`; `blf-testing` trägt die der Ports in `blf-api`. Beide zusammen sind „das Testkit“.
2. **Kanten.** `open-iam-testing` hängt von `open-iam-api`, `open-iam-domain`, `blf-api`, `blf-model` und `blf-testing`
   ab, von nichts sonst; insbesondere von keinem Fachmodul der Anwendungsschicht, keinem Adapter und keinem
   Provisionierungsziel. `blf-testing` hängt von keinem IAM-Modul ab. Die Kanten der Schichten folgen
   [ADR-0068](0068-rollen-der-schichten-und-regel-id-im-architecture-check.md) Nr. 2 (jede Kante nach innen): neue
   Schicht `iam-werkzeug` (Rolle `app`) mit Kanten zu `kern-port`, `kern-domain`, `iam-port`, `iam-domain`, `iam-types`
   und `werkzeug`. Eine andere Kante ist eine Änderung dieser Entscheidung.
3. **Ein Gate, ein Bericht.** `make contract-test` führt die Fälle beider Module; das Ergebnis ist ein Bericht nach
   [`SPEC-081`](../../../spec/specification.md#spec-081--ci-gates-und-reports) mit `modul` je Befund, ein Exit nach
   `SPEC-121` Nr. 4 (der schlechtere Zweig gilt). Ein Port der geschlossenen Liste
   ([`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis) Nr. 1) ohne Fall in dem
   Modul, das seinen Port-Modul-Teil trägt, bleibt ein Fehler des Prüfaufbaus (Exit `2`). Wie die beiden Läufe
   zusammenkommen, legt der Bau fest.
4. **Anwender.** Wer Adapter beider Linien prüft, bindet `blf-testing` und `open-iam-testing` als
   `testImplementation`; die Anwenderdokumentation nennt je Port das Modul der Fälle
   ([`SPEC-299`](../../../spec/specification.md#spec-299--eigener-adapter-zugang-zu-ports-vertragsfällen-und-hilfsartefakten)
   Nr. 4).

Nicht abgelöst wird eine `Accepted`-ADR: [ADR-0068](0068-rollen-der-schichten-und-regel-id-im-architecture-check.md)
Nr. 1 und 2 erlauben eine neue Schicht der Rolle `app` und Kanten nach innen;
[ADR-0001](0001-hexagonale-kotlin-module.md),
[ADR-0067](0067-port-module-und-domain-modelle.md) und [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) nennen
das Testkit nicht. Die Änderung trifft allein Spezifikation (fortschreibbar) und Konfiguration.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Nichts ändern: die Fälle der IAM-Ports entfallen oder warten | Keine Regeländerung | [`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) (Boundary eigener Adapter) und `SPEC-299` Nr. 2 verlangen die Fälle für jeden Port; `TGT-CT`, `REF-CT`, `SRC-CT` und die Fälle der Use-Case-Ports hätten keinen Ort; M2 bliebe unerreichbar |
| B — `blf-testing` darf `open-iam-api` nutzen (Kante Werkzeug → `iam-port`, Allowlist erweitert) | Kleinste Änderung: eine Kante, eine Allowlist, ein Modul bleibt das Testkit | BLF-Artefakt hängt an der IAM-Linie: `blf-bom` führt kein `open-iam-api`, die Auflösung ohne Version scheitert, die getrennte Versionierung ([`LH-FA-17`](../../../spec/lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases)) reißt; ein BLF-Anwender zieht die IAM-Ports; Prüfung „Kern ohne IAM“ ([`SPEC-061`](../../../spec/specification.md#spec-061--modul-abhängigkeitsregeln)) verliert ihre klare Grenze für das Werkzeug |
| C — Fälle der IAM-Ports als Test-Fixtures (`testFixtures`) von `open-iam-api` | Kein neues Modul in der Matrix | Port-Modul trägt Werkzeug-Code; zweite Publikationskoordinate mit Klassifikator außerhalb der Matrix; `src/testFixtures` ist von `architecture-check` ausgenommen, die Kanten des Werkzeugs blieben ungeprüft |
| D — Fälle je in `src/test` der IAM-Module | Kein neues Artefakt | Nicht öffentlich: Ein Anwender erreicht sie nicht (`SPEC-299` Nr. 2 d), [`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität)); Fälle eines Ports lägen in dem Modul, das ihn nutzt, nicht in dem, das ihn prüft |
| **E — eigenes Modul `open-iam-testing`, nutzt `blf-testing` (gewählt)** | BLF bleibt IAM-frei, jede Linie trägt ihre Fälle, ein Artefakt je Linie im eigenen BOM; Kanten nach innen und je Allowlist prüfbar; Bericht, Sperren und Hilfen aus `blf-testing` wiederverwendet; Anwender bindet nur, was er prüft | Ein Artefakt mehr (Matrix, BOM, Sollform, Release-Gates, Dokumentation); zwei Test-Tasks für ein Gate, deren Berichte zusammenkommen müssen; Anwender beider Linien bindet zwei Artefakte |

## Konsequenzen

- Positiv: Die Fälle aller IAM-Ports haben einen öffentlichen Ort; die Trennung von BLF- und IAM-Linie gilt auch für das
  Werkzeug und ist je Build-Datei maschinell geprüft.
- Positiv: Die Allowlist von `blf-testing` bleibt unverändert; jede künftige Kante auf ein IAM-Modul färbt
  `architecture-check` rot, ohne eine Ausnahme.
- Negativ: Der Bau des Gates wächst um den Lauf eines zweiten Moduls und die Zusammenführung der Berichte.
  Akzeptiert: Beides ist ein Skript-Schritt in `tools/repo/`; ein Eingriff in das Berichtsformat nach `SPEC-081` ist
  nicht nötig (Trigger unten).
- Negativ: Die Zuordnung „welches Modul trägt den Fall“ muss je Port in der Anwenderdokumentation stehen, sonst sucht
  ein Anwender im falschen Artefakt. Akzeptiert: Die Pflicht steht schon in `SPEC-299` Nr. 4 („wo der Vertrag je Port
  steht“); sie wächst um eine Spalte.
- Folgepflicht: Ein Slice legt das Modul an (Verzeichnis, Build-Datei, `settings.gradle.kts` samt Sollform,
  `.a-check.yml`: Schicht, Kanten, Zone der Sperrliste, Wurzeln, Zeile unter `shapes`), zieht `make contract-test` nach
  und bringt die Beispiele nach [ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 1; die
  Zeile in `harness/README.md` §Sensors und die Anwenderdokumentation ziehen im selben Slice nach. Die Spezifikation
  trägt die Änderung ab Annahme dieser ADR im Wortlaut ihrer Abschnitte; vor dem Slice stehen die Fälle der IAM-Ports
  (`TGT-CT`, `REF-CT`, `SRC-CT`, weitere) in keinem Modul.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target |
|---|---|---|
| a-check (`shapes`) | Allowlist der Build-Datei von `open-iam-testing`: nur `open-iam-api`, `open-iam-domain`, `blf-api`, `blf-model`, `blf-testing`; Allowlist von `blf-testing` ohne jede Kante auf ein IAM-Modul (`shape-unlisted`) | `make architecture-check` |
| a-check (`layers`, `edges`) | Schicht `iam-werkzeug` hat nur Kanten nach innen; ein Import aus `iam.api` in `blf/testing` ist `wrong-direction` | `make architecture-check` |
| a-check (Sollform) | `settings.gradle.kts` führt `open-iam-testing` unter `iam/testing` genau wie `tools/repo/architecture-settings.gradle.kts` | `make architecture-check` |
| Beispiele (ADR-0073) | je ein Fall in `SPEC-082`: Build-Datei von `blf-testing` mit Kante auf `open-iam-api`; Build-Datei von `open-iam-testing` mit Kante auf `open-iam-identity` | `make architecture-fixtures` |
| Prüfaufbau | Ein Port der geschlossenen Liste ohne Fall im Modul seiner Linie: Exit `2` | `make contract-test` |
| Beispiel-Adapter | `OWN-ADAPTER-06`: ein Adapter für `IdentitySource` besteht die Fälle aus `open-iam-testing` und fällt unter Verletzung | `make contract-test` |

## Re-Evaluierungs-Trigger

Die Entscheidung wird erneut geprüft, wenn eine dieser Bedingungen eintritt:

- ein Slice braucht für `open-iam-testing` eine Kante außerhalb der Allowlist (etwa auf ein Fachmodul der
  Anwendungsschicht);
- das Zusammenführen der Berichte beider Module verlangt eine Änderung des Berichtsformats von `SPEC-081`;
- das Lastenheft verlangt „das Testkit“ als genau ein Artefakt, oder ein Anwender-Befund zeigt, dass zwei Artefakte
  mehrfach falsch eingebunden werden.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-03 | Proposed | [slice-148](../planning/done/slice-148-testkit-modul-der-iam-ports.md) |
| 2026-12-08 | Accepted | Freigabe des Operators für die vorliegende Fassung |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
