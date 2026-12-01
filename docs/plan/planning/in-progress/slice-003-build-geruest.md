# Slice slice-003: Build-Gerüst der Module und `make test`

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus
`open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD
bleiben leer.

**Welle:** wave-001-geruest-und-gates.

**Bezug:** [LH-FA-16](../../../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom),
[LH-QA-15](../../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
[LH-RB-01](../../../../spec/lastenheft.md#lh-rb-01--plattform-kotlin-jvm-und-betriebsmodelle);
[ADR-0001](../../adr/0001-hexagonale-kotlin-module.md),
[ADR-0008](../../adr/0008-generischer-framework-kern.md),
[ADR-0012](../../adr/0012-maven-modularisierung-bom-versionierung.md),
[ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md),
[ADR-0057](../../adr/0057-laufzeitversionen-je-baustein.md),
[ADR-0063](../../adr/0063-gepinnte-werkzeuge-und-testumgebungen.md).

**Berührte Spec-Stellen:** `SPEC-024`, `SPEC-061`, `SPEC-107`, `SPEC-110`, `SPEC-199`, `SPEC-279`.

**Verantwortlich:** Claude Code (Zweig `main`)

**Autor:** Claude Code (Planner). **Datum:** 2026-11-28.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein frischer Klon übersetzt und testet die Module beider Matrizen mit den gepinnten Werkzeugen und `make`.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Prüfung verbotener Abhängigkeiten — `slice-004` übernimmt sie.
- Suppression- und SOLID-Prüfung — `slice-005` übernimmt sie.
- Ports, Typen und Fachlogik; die Module bleiben bis auf den Nachweis des Test-Laufs leer — ohne die Port-Welle
  entstünden in jeder Session eigene Entwürfe.
- Publikationsmetadaten, BOM-Inhalt, Signatur und SBOM — es gibt noch keinen Release-Kandidaten (`wave-008-release`).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Jedes Artefakt aus `SPEC-107` und `SPEC-110` hat im Gradle-Build seinen Ort mit nur erlaubten Projektkanten,
      übersetzt mit den gepinnten JDKs für die Ziel-JDK nach `SPEC-199`
      ([LH-FA-16](../../../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom),
      [LH-RB-01](../../../../spec/lastenheft.md#lh-rb-01--plattform-kotlin-jvm-und-betriebsmodelle)).
- [x] `make test` übersetzt alle Module und fährt die Tests ohne Netz, hängt an `GATE_CHECKS`, und ein absichtlich
      roter Test lässt `make gates` fehlschlagen (`SPEC-024`).
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review.
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben oder „keine Beobachtung“ in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) prüft die Closure der Welle.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `settings.gradle.kts`, `build-logic/`, `gradle.properties` | neu | Modulliste an einer Stelle; gemeinsame Build-Konfiguration |
| `blf/`, `iam/`: je Artefakt ein Verzeichnis mit `build.gradle.kts` | neu | Zuschnitt `SPEC-107`, `SPEC-110`; Verzeichnisse nach den Rollen von `SPEC-279` Nr. 2 |
| `gradlew`, `gradle/wrapper/` | neu | Gradle-Distribution und Wrapper-JAR mit Prüfsumme (`AGENTS.md` §3.1) |
| `gradle/libs.versions.toml`, `gradle/verification-metadata.xml` | neu | Feste Versionen und Prüfsummen dessen, was der Build bezieht |
| `gradle/jvm-targets.properties` | neu | Übersetzungsziel und Ausnahme je Artefakt (`SPEC-199`) |
| `tools/repo/gradle.sh` | neu | Findet JDKs und Gradle-User-Home und ruft den Wrapper auf |
| `tools/repo/environment-inventory.txt` | update | Programme, die `gradlew` aufruft |
| `repo.mk` | update | `make test` in `GATE_CHECKS`, `make build-fetch`, `make build-checksums` |
| `.viper.sh` | update | Legt `.harness/state/tools` an und ruft `make build-fetch` |
| `.gitignore` | neu | Build-Ausgaben |
| `harness/README.md`, `README.md`, `README.de.md` | update | Zeile je Target; Aussagen zu Build- und Test-Gates nachziehen |
| Entwicklerdokumentation unter `docs/developer/` (MR-002) | neu | Wie gebaut und getestet wird |
| Ein Test in `blf-api`, ein zeitweiser roter Gegenfall | neu | Nachweis, dass das Gate fehlschlagen kann |

**Werkzeuge finden:** `make` liest dafür keine Umgebungsvariable. `.viper.sh` darf in einer eigenen Shell laufen; es
legt im Klon die Verknüpfung `.harness/state/tools` auf sein Werkzeugverzeichnis an. Darunter liegen die JDKs je
gepinnter Version und das Gradle-User-Home. Nachweis: Einrichten und `make gates` mit `env -i` in einem frischen Klon,
`make gates` ohne Netz.

`tools/repo/tool-pins.txt` bleibt unverändert: Beide JDKs stehen dort, und was der Build selbst bezieht, pinnt die
Build-Konfiguration ([ADR-0063](../../adr/0063-gepinnte-werkzeuge-und-testumgebungen.md) Nr. 1).

**Code-Gate-Fragment von `ai-harness-init`:** Das Werkzeug (v0.11.0) liefert eines für Kotlin
(`add-lang kotlin <pfad>`, ermittelt aus `--help` und den Zeichenketten des Programms; nicht ausgeführt). Es wird
**nicht** genutzt: Sein Fragment baut und testet je Target mit `docker build` aus einem per Tag benannten Image ohne
Digest und bezieht die Abhängigkeiten dabei aus dem Netz. Das widerspricht
[ADR-0063](../../adr/0063-gepinnte-werkzeuge-und-testumgebungen.md) (Option A verworfen, Werkzeuge per Version und
Prüfsumme) und dem netzlosen `make test`; das Skelett kennt zudem ein Modul, nicht die Matrizen.

**Zuordnung Gradle-Projekt zu Artefakt:** 1:1, Projektname gleich `artifactId`, Verzeichnisname gleich Artefaktname,
Group-ID nach `SPEC-201`; der Projektpfad bleibt `:<artifactId>`, allein `projectDir` zeigt den Ort. Kein weiteres
Projekt trägt Code; `build-logic` ist ein eingebundener Build ohne Artefakt. Die Kanten sind eine Teilmenge der
erlaubten Richtung.

Die Verzeichnisse zeigen den hexagonalen Aufbau
([ADR-0001](../../adr/0001-hexagonale-kotlin-module.md), Vorgabe des Nutzers). Geprüft gegen die Rollentabelle in
`SPEC-279` Nr. 2: keine Abweichung der Hauptrolle. Ein Verzeichnis zeigt allein die Hauptrolle; eine zweite Rolle
(`SPEC-279` Nr. 2 b)) bleibt ein Paket im Modul. Ports haben kein eigenes Verzeichnis, sie liegen in Kern und
Anwendungsschicht.

| Verzeichnis | Gradle-Projekt = Artefakt | Projektkanten | Ziel-JDK |
|---|---|---|---|
| `blf/core/` | `blf-api` | keine | 21 |
| `blf/domain/` | `blf-model` | `blf-api` | 21 |
| `blf/core/` | `blf-rules`, `blf-process` | `blf-api`, `blf-model` | 21 |
| `blf/core/` | `blf-engine`, `blf-catalog` | `blf-api`, `blf-model`, `blf-rules` | 21 |
| `blf/core/` | `blf-security` | `blf-api`, `blf-model` | 21 |
| `blf/core/` | `blf-policy` | `blf-api`, `blf-model`, `blf-rules`, `blf-engine` | 21 |
| `blf/adapters/driving/` | `blf-security-oidc`, `blf-spring-boot-starter` | `blf-api` | 21 |
| `blf/adapters/driving/` | `blf-micronaut` | `blf-api` | 25 |
| `blf/adapters/driven/` | `blf-persistence-postgresql`, `blf-archive-postgresql` | `blf-api` | 21 |
| `blf/adapters/driven/` | `blf-messaging-kafka`, `blf-messaging-nats` | `blf-api` | 21 |
| `blf/adapters/driven/` | `blf-process-temporal`, `blf-observability-otel` | `blf-api` | 21 |
| `blf/testing/` | `blf-testing` | `blf-api`, `blf-model` | 21 |
| `blf/bom/` | `blf-bom` | keine (`java-platform` ohne Einträge) | — |
| `iam/application/` | `open-iam-api` | `blf-api`, `blf-model` | 21 |
| `iam/application/` | `open-iam-identity`, `open-iam-access`, `open-iam-provisioning` | `open-iam-api`, `blf-api` | 21 |
| `iam/application/` | `open-iam-governance` | `open-iam-api`, `blf-api`, `open-iam-access` | 21 |
| `iam/types/` | `open-iam-identity-types`, `open-iam-access-types`, `open-iam-provisioning-types` | `blf-api` | 21 |
| `iam/adapters/driven/sources/` | `open-iam-source-csv`, `open-iam-source-successfactors` | `open-iam-identity`, `open-iam-api`, `blf-api` | 21 |
| `iam/adapters/driven/connectors/` | `open-iam-connector-keycloak`, `-scim`, `-ldap`, `-active-directory`, `-jdbc`, `-successfactors` | `open-iam-provisioning` | 21 |
| `iam/adapters/driven/connectors/` | `open-iam-connector-aws-iam`, `-aws-identity-center`, `-kubernetes`, `-vault`, `-azure`, `-google` | `open-iam-provisioning` | 21 |
| `iam/bom/` | `open-iam-bom` | keine (`java-platform` ohne Einträge) | — |

**Angehalten — Port- und IAM-Domain-Module (Vorgabe des Nutzers):** Eigene Module für Driving und Driven Ports
(`blf-ports-*`, `open-iam-ports-*`) und für das IAM-Domain-Modell (`open-iam-domain`) sind **nicht umgesetzt**; allein
der Ort von `blf-model` unter `blf/domain/` ist umgesetzt.
[ADR-0008](../../adr/0008-generischer-framework-kern.md) (Accepted) entscheidet, dass der Kern seine Konzepte „über die
Ports in `blf-api`“ bereitstellt; die Port-Module widersprechen dem. Die Vorgabe verlangt dann Anhalten ohne Änderung
der ADR; `open-iam-domain` und die Port-Module sind zusammen umzusetzen. Nötig ist zuerst eine Folge-ADR. Spezifikation
und Module stehen unverändert auf `SPEC-107`, `SPEC-110` und `SPEC-279`.

**Tests:** Sie binden an [LH-RB-01](../../../../spec/lastenheft.md#lh-rb-01--plattform-kotlin-jvm-und-betriebsmodelle)
(beide JDK-LTS-Versionen): Ein Test in `blf-api` prüft die JDK des Laufs und die Class-Datei-Version; er läuft auf 21
und 25. Die Projektkanten zu [LH-FA-16](../../../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom)
werden einmal gegen die Matrizen ausgelesen; ein Gate dafür liefert `slice-004`. Gegenproben: roter Test, falsches
Übersetzungsziel, verfälschte Prüfsumme, fehlende JDK, Lauf ohne Netz.

**Nacharbeit zum Review** (Bericht
[slice-003](../../../reviews/2026-12-01-slice-003-build-geruest.md)):

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `tools/repo/build-tools-verify.sh`, `repo.mk` | neu | F-1: jedes gepinnte Werkzeug und Gradle; Werkzeugprüfungen vor jedem inhaltlichen Check |
| `tools/repo/gradle.sh`, `.viper.sh` | update | F-3, F-5, F-7; `make build-fetch` führt keine Tests aus |
| `spec/specification.md` | update | F-1: `SPEC-487`; eigener Commit |
| `build-logic/` | update | F-2: unbekannter Schlüssel in `jvm-targets.properties` bricht den Build |
| `harness/README.md`, `harness/sensors/environment-check.md`, Entwicklerdoku | update | Zeile und Grenze des Gates |
| Slice-Plan slice-004 | update | F-8 |

Tests: je Befund eine Gegenprobe in einem Wegwerf-Klon.

**Reihenfolge:** zuerst der kleinste durchgängige Stand (`blf-api` mit Test, `make test` netzlos, in `make gates`),
dann die übrigen Projekte.

Ansatz:

- Vor dem ersten Diff ist geklärt, ob das Werkzeug `ai-harness-init` für Kotlin ein eigenes Code-Gate-Fragment liefert
  und ob es genutzt wird.
- Welches Gradle-Projekt welches Artefakt trägt, steht hier, bevor Dateien entstehen (`SPEC-107`: Artefakte sind nicht
  zwingend 1:1 Projekte).
- Die Dateien, die jede spätere Session ändert (Modulliste, Versionskatalog, `repo.mk`), sind so geschnitten, dass ein
  neues Modul möglichst eine Zeile ist.
- Container-, Netz- und Volume-Namen sind je Klon eindeutig (Closure-Kriterium der Welle).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Der Trigger der Welle `wave-001-geruest-und-gates` ist eingetreten, und
[ADR-0001](../../adr/0001-hexagonale-kotlin-module.md),
[ADR-0008](../../adr/0008-generischer-framework-kern.md),
[ADR-0012](../../adr/0012-maven-modularisierung-bom-versionierung.md),
[ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md),
[ADR-0057](../../adr/0057-laufzeitversionen-je-baustein.md) und
[ADR-0063](../../adr/0063-gepinnte-werkzeuge-und-testumgebungen.md) stehen auf `Accepted`: Sie tragen Zuschnitt,
Gates, Laufzeitversionen und Werkzeuge des Gerüsts.

**Rückführungen:**

- `in-progress` → `next`: Gerüst und Test-Gate passen nicht in einen Lauf.
- `in-progress` → `open`: Die Abhängigkeiten lassen sich nicht netzlos bereitstellen.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Review-Report liegt vor, `make gates` ist auf einem frischen Klon grün, und die Closure-Notiz nennt
den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Gates laufen ohne Netz (`harness/README.md`, Safety and scope boundaries); der Weg, Abhängigkeiten gepinnt
  bereitzustellen, ist offen. — **Ausgang:** entfallen: `make build-fetch` holt sie mit Prüfsummen, `make test` läuft
  ohne Netz.
- Verschiedene Ziel-JDKs (`SPEC-199`) verlangen mehr als eine Toolchain im Image. — **Ausgang:** entfallen: Beide JDKs
  sind in `tools/repo/tool-pins.txt` gepinnt und werden vom Rechner bereitgestellt.
- Laufende Spec-Änderungen an der Modulmatrix verschieben den Zuschnitt. — **Ausgang:** eingetreten: `slice-039`
  (eigene Module für Ports und Domain-Modell).
- Gebaut wird allein mit einer Kotlin-Version; die vorherige Minor-Version aus `SPEC-199` wird weder übersetzt noch
  getestet ([LH-RB-01](../../../../spec/lastenheft.md#lh-rb-01--plattform-kotlin-jvm-und-betriebsmodelle)). —
  **Ausgang:** weiter offen: → `BEO-ALL/zugesagte-versionsbreite-ungebaut` im Register.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register (vorhandene `BEO-<KUERZEL>/<slug>` **zitieren** statt neu
formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das
Feld `liegt in` steht **nur**, wenn mit diesem Slice wirklich etwas verkörpert
wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks). Ging der Gegenstand an einen anderen Slice oder entfiel er, trägt
diese Sektion die Zeile `Gegenstand:` mit Kennung oder Grund und jedes Risiko
aus §6 seinen Ausgang; die Liefer-Punkte der DoD bleiben leer
(`modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer
übernimmt).

- **Was hat funktioniert:** `.viper.sh` und `make gates` laufen auf einem frischen Klon ohne Netz grün (Stand
  `99d88e0`). Das Review fand das fehlende Gate für die Werkzeugversionen.
- **Was ging anders als geplant:** Die Folgepflicht aus
  [ADR-0063](../../adr/0063-gepinnte-werkzeuge-und-testumgebungen.md)
  (Gate für die Versionen der Build-Werkzeuge) hatte keinen Träger; sie ist als `make build-tools-verify` geliefert,
  `SPEC-487` ist nachgezogen. Während des Slice kamen Vorgaben hinzu: Ordner nach Rollen im Hexagon (umgesetzt),
  eigene Module für Ports und Domain-Modell (an `slice-039`, weil
  [ADR-0008](../../adr/0008-generischer-framework-kern.md) die Ports in `blf-api` nennt).
- **Reviews:** `docs/reviews/2026-12-01-slice-003-build-geruest.md` mit Nachschau.
- **Steering-Loop-Eintrag:** Benannte Spec-Lücke: Die Basispakete je Modul sind nirgends festgelegt; `slice-039`
  legt sie mit dem ersten Code fest.
- **Beobachtungs-Register (`../observations/`):** `BEO-ALL/folgepflicht-einer-adr-ohne-traeger` und
  `BEO-ALL/zugesagte-versionsbreite-ungebaut` neu angelegt, je Beleg `evidence/slice-003.md`.
- **Folge-Slices:** `slice-039`.
- **Offen, nicht Teil dieses Slice:** `AGENTS.md` §3.1 sagt noch, es gebe kein Gate für die Werkzeugversionen; die
  Änderung braucht die Zustimmung des Nutzers. `make docs-check` läuft ohne Werkzeugprüfung. Die Prüfsummen des
  Bezogenen entstehen beim ersten Laden ohne Herkunftsprüfung; der Import in eine IDE ist nicht erprobt.
- **Risiken aus §6:** siehe §6.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** Es gilt die Default-Sub-Area `*` aus `harness/conventions.md`; eine feinere
Sub-Area ist dort nicht deklariert.

**Vorgelagert — offene Beobachtungen sichten:** ein Eintrag in `*`, `BEO-ALL/urheberregeln-oeffnen-ketten` (1×). Er
betrifft Regeln zu auslösenden Personen, nicht diesen Gegenstand.

Alle berührten Sub-Areas GF.
