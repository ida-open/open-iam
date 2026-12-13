# ADR-0108: Gebundene Doubles als Test-Fixtures, Satzspeicher über deklarierte Tabellen

**Status:** Accepted

**Datum:** 2026-12-12

**Autor:** Claude (Architect)

**Supersedes:** [ADR-0106](0106-steuerbare-uhr-im-testkit.md), allein in der Zone von `SOLID-ZEIT-01` (Nr. 3 a)):
Sie kommt um `**/src/testFixtures/**` hinzu (Nr. 5 unten). Alles Übrige der 0106 gilt fort.

**Bezug:**
[`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[`LH-QA-15`](../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
[`LH-QA-22`](../../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen),
[ADR-0102](0102-teststufen-unit-integration-e2e.md) (Nr. 1 a), Nr. 7),
[ADR-0092](0092-testkit-der-iam-ports-als-eigenes-modul.md),
[ADR-0069](0069-a-check-allein-als-architektur-pruefer.md),
[ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md),
[ADR-0106](0106-steuerbare-uhr-im-testkit.md) — teilweise abgelöst, siehe `Supersedes`

**Schärft:**
[`SPEC-061`](../../../spec/specification.md#spec-061--modul-abhängigkeitsregeln) (Test-Fixtures ohne produktive Kante),
[`SPEC-107`](../../../spec/specification.md#spec-107--blf-modulmatrix) (Zeile `blf-testing`),
[`SPEC-110`](../../../spec/specification.md#spec-110--iam-artefaktmatrix) (Zeilen der vier Anwendungsmodule),
[`SPEC-299`](../../../spec/specification.md#spec-299--eigener-adapter-zugang-zu-ports-vertragsfällen-und-hilfsartefakten)
(Nr. 2: Doubles gehören nicht zur öffentlichen API des Testkits),
[`SPEC-441`](../../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler) (Fälle `PERS-CT-10` und
`PERS-CT-14` über Probetabellen),
[`SPEC-446`](../../../spec/specification.md#spec-446--datensätze-und-recordstore) (Nr. 2 und Nr. 3 f) für das Double),
[`SPEC-111`](../../../spec/specification.md#spec-111--solid-regelmatrix) (Zone von `SOLID-ZEIT-01`),
[`SPEC-542`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) (Ort der Unit-Fälle). Diese ADR
ändert keine Spec-Datei; die Schärfungen landen mit dem umsetzenden Slice.

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

[ADR-0102](0102-teststufen-unit-integration-e2e.md) Nr. 1 a) verlangt für die Unit-Stufe Fakes, die die Vertragsfälle
des Testkits bestehen. Gebunden in diesem Sinn sind heute allein die `Memory*`-Doubles unter `memory/` im Testquellsatz
von `blf-testing`; `MemoryContracts` fährt die Vertragsfälle gegen sie, die Verletzungsfälle (`ContractViolationTest`
und Verwandte) zeigen mit eingespielten Defekten (`Defect`), dass jeder Fall rot wird. Die Doubles importieren allein
`blf-api` und die Hauptquellen von `blf-testing`, keinen Core. Nr. 7 derselben ADR lässt keinen Zuwachs im Durchstich
zu; dessen Logikfälle müssen in ihre Unit-Stufe ziehen. Zwei Lücken halten das auf.

**Ort.** Ein Testquellsatz ist nur im eigenen Test-Task sichtbar. Die Allowlist unter `shapes` in `.a-check.yml` lässt
aus `open-iam-identity` und `open-iam-access` in jeder Konfiguration nur `open-iam-api`, `open-iam-domain`, `blf-api`
und `blf-model` zu; `blf-testing` darf nach
[`SPEC-107`](../../../spec/specification.md#spec-107--blf-modulmatrix) von keinem IAM-Modul abhängen und
`open-iam-testing` nach [`SPEC-110`](../../../spec/specification.md#spec-110--iam-artefaktmatrix) von keinem
Fachmodul der Anwendungsschicht. Für die Kern-Module gibt es den Weg schon: `blf-testing` darf `blf-engine` und
`blf-process` im Test-Task einbinden, und die Engine- und Prozessfälle laufen dort. Für die IAM-Anwendungsmodule gibt
es keinen Test-Task, der das Modul und die Doubles zugleich sieht.

**Satzspeicher.** `MemoryRecordStore` kennt allein die Vertragstabellen (`id`, Index `(grp, rank)`, eindeutiger Index
`code`, Kindtabelle mit Fremdschlüssel, Installationstabelle) und weist jede andere ab; geordnet und begrenzt wird nur
über `Integer` und `Text`. `PERS-CT-14` läuft als Teilfall „ohne den Typ uuid“. Die Module deklarieren ihre Tabellen
als Ressource unter `META-INF/open-iam/schema/` nach
[`SPEC-446`](../../../spec/specification.md#spec-446--datensätze-und-recordstore) Nr. 2; dort stehen Schlüssel aus
`uuid`, Grenzen auf `datetime`, Indizes mit `type: equality` über `json` und Fremdschlüssel. Der Persistenzadapter
liest diese Ressourcen und bedient allein die deklarierten Tabellen. Ein eigener Fake je Modul hätte keinen
Vertragslauf und bräche Nr. 1 a).

**Ordnung von `uuid`.** PostgreSQL ordnet `uuid` nach den 16 Bytes ohne Vorzeichen. `java.util.UUID.compareTo`
vergleicht die beiden Hälften als `long` mit Vorzeichen; ein Double, das es benutzt, ordnet anders als der Adapter.

**Reichweite der Prüfer.** a-check nimmt `**/src/testFixtures/**` wie `**/src/test/**` aus
([ADR-0069](0069-a-check-allein-als-architektur-pruefer.md)); `make solid-check` hält `SOLID-ZEIT-01` nach
[ADR-0106](0106-steuerbare-uhr-im-testkit.md) Nr. 3 a) in `/src/test/` und in den Hauptquellen unter `blf/testing/` und
`iam/testing/`, nicht in `src/testFixtures/`. `blf-testing` wird als Vertragsartefakt aus `components["java"]`
veröffentlicht (`openiam.vertragsverbraucher`); ein Test-Fixtures-Teil käme dort ungefragt als weitere Variante mit.

## Entscheidung

Wir wählen **die gebundenen Doubles als Test-Fixtures von `blf-testing`, eine Testkante der IAM-Anwendungsmodule
dorthin und einen Satzspeicher, der die deklarierten Tabellen aus den Schemaressourcen liest und dessen Formen über
Probetabellen an den Vertrag gebunden sind** (Option A2 mit S1).

1. **Ort der Doubles.** `blf-testing` wendet das Gradle-Plugin `java-test-fixtures` an. Die Doubles unter `memory/`
   mit `Defect` und den Typen, die sie brauchen, ziehen nach `src/testFixtures/`. `MemoryContracts` und die
   Verletzungsfälle bleiben im Testquellsatz und fahren die Doubles von dort; der Vertragslauf bleibt im Test-Task von
   `blf-testing` und in `make contract-test`. Die Test-Fixtures hängen allein von `blf-api`, den Hauptquellen von
   `blf-testing` und dem YAML-Leser nach Nr. 3 ab, nie von einem Core-Modul.
2. **Ort der Unit-Fälle.**
   - a) **IAM-Anwendungsmodule:** im eigenen Test-Task des Moduls. `open-iam-identity`, `open-iam-access`,
     `open-iam-governance` und `open-iam-provisioning` dürfen genau die Kante
     `testImplementation(testFixtures(project(":blf-testing")))` führen, in keiner anderen Konfiguration. Ein Modul
     bekommt sie mit dem Slice, der seine Fälle umzieht.
   - b) **Kern-Module:** unverändert im Test-Task von `blf-testing`, das sie schon einbindet. Eine Kante aus einem
     Kern-Modul zu den Test-Fixtures deckt diese ADR nicht.
   - c) Ein Fall, der neben der Logik seines Moduls ein zweites Fachmodul, die Engine oder die Komposition bindet, ist
     keine Unit seines Moduls; diese ADR gibt ihm keinen Ort.
3. **Satzspeicher über deklarierte Tabellen.** Das Double von `RecordStore` liest wie der Adapter jede Ressource
   `META-INF/open-iam/schema/*.yaml` des Klassenpfads, dazu die Deklarationen, die der Aufrufer ausdrücklich übergibt,
   und bedient allein die darin deklarierten Tabellen. Es hält Primärschlüssel, eindeutige und einfache Indizes,
   Indizes `type: equality`, Fremdschlüssel mit `restrict`, `required` und `max_length` wie
   [`SPEC-470`](../../../spec/specification.md#spec-470--schemaformat-der-schemadatei) und ordnet nach
   [`SPEC-446`](../../../spec/specification.md#spec-446--datensätze-und-recordstore) Nr. 3 f) für jeden Typ, der in
   einem Schlüssel oder Index steht; `uuid` nach den Bytes ohne Vorzeichen, `datetime` in Mikrosekunden, `json` als
   Wert. Gelesen wird mit `snakeyaml-engine`, das der Katalog schon führt; `blf-testing` bekommt
   `testFixturesImplementation(libs.snakeyaml.engine)`.
4. **Bindung über Probetabellen.** Die Vertragstabellen von heute werden deklarierte Tabellen einer Probe-Deklaration,
   die das Testkit als Ressource außerhalb von `META-INF/open-iam/schema/` führt; dazu kommt je Form aus Nr. 3 eine
   Probetabelle — Schlüssel aus einer und aus mehreren Spalten, Ordnung und Grenzen je Typ, Gleichheitsindex,
   Fremdschlüssel, `required`, `max_length`. Die Fälle von `RecordStore` laufen über diese Tabellen gegen das Double in
   `make test` und gegen den Persistenzadapter in seiner Integrationseinheit; deren Deklaration der Probetabellen prüft
   der Integrationslauf vor dem ersten Fall auf Gleichheit mit der des Testkits. Eine Deklaration mit einer Form, für
   die keine Probetabelle läuft, weist das Double beim Laden ab, statt sie zu bedienen.
5. **Prüfer folgen dem Ort.** Die Zone von `SOLID-ZEIT-01` umfasst zusätzlich `**/src/testFixtures/**`. Der
   Test-Fixtures-Teil von `blf-testing` wird nicht veröffentlicht: `blf-testing` nimmt seine Varianten aus der
   Komponente `java` heraus, das Vertragsartefakt bleibt, wie es ist.
6. **Gate-Änderung nach `AGENTS.md` §3.6.** Die Kante nach Nr. 2 a), das Plugin, die Abhängigkeit und die Anweisung
   nach Nr. 5 in der Build-Datei von `blf-testing` erweitern die Allowlist unter `shapes`. Das ist eine Lockerung der
   Architekturregel, und diese ADR ist die dort verlangte. Die Zone nach Nr. 5 ist eine Verschärfung.

## Verglichene Alternativen

**Ort.**

| Option | Pro | Contra |
|---|---|---|
| A0 — nichts tun, die Fälle bleiben im Durchstich | keine Regeländerung | widerspricht Nr. 7 der [ADR-0102](0102-teststufen-unit-integration-e2e.md) auf Dauer; ein Fehler nennt weiter nicht, ob Logik oder Adapter bricht |
| A1 — Doubles in die Hauptquellen von `blf-testing` | a-check und `SOLID-ZEIT-01` decken den Pfad schon; Kante wie beim Keycloak-Connector | Doubles und `Defect` werden öffentliche, veröffentlichte API des Testkits und fallen unter den ABI-Vergleich; rund 18 000 Zeilen Testgerüst als Vertrag |
| **A2 — Doubles als Test-Fixtures von `blf-testing` (gewählt)** | Doubles erreichbar ohne öffentliche API; Gradle-Mittel ohne neues Artefakt; a-check unverändert in der Reichweite; der Vertragslauf bleibt, wo er ist | Plugin, Kante und Veröffentlichung brauchen Zeilen in der Allowlist; Zone von `SOLID-ZEIT-01` muss mitgehen; jede Änderung an `blf-testing` macht die Stempel der IAM-Module ungültig |
| A3 — neues internes Modul unter `blf/testing/` mit den Doubles in den Hauptquellen | eigenes Modul, in der Zone von `SOLID-ZEIT-01` | a-check prüft die Hauptquellen; die Audit-Muster unter `constructs` und die Paketwurzeln brauchen den neuen Pfad; Vertrags- und Verletzungsfälle müssen mitziehen; neues Modul in Sollform, Schichten und Matrix |
| A4 — Fälle im Test-Task von `referenzanwendung` oder eines neuen Testmoduls ohne Hauptquellen | `referenzanwendung` hat keine Zeile unter `shapes` | sieht die Testausgabe von `blf-testing` nur über eine Quellsatz-Kante zwischen Projekten; die Fälle würden Unit der Komposition statt ihres Moduls |

**Satzspeicher.**

| Option | Pro | Contra |
|---|---|---|
| S0 — Fake je Modul | klein, ohne Testkit-Änderung | ohne Vertragslauf; bricht Nr. 1 a) |
| **S1 — Deklaration aus den Schemaressourcen, Formen über Probetabellen (gewählt)** | dieselbe Quelle wie der Adapter; eine Abweichung in Ordnung oder Index zeigt der Vertrag an beiden Seiten | Abhängigkeit auf `snakeyaml-engine` im Testkit; Probetabellen auch in der Integrationseinheit des Adapters |
| S2 — Tabellen als Kotlin-Werte, die der Fall selbst deklariert | kein YAML-Leser, keine neue Abhängigkeit | der Fall kann einen Index annehmen, den das Modul nicht deklariert; die Unit-Stufe hielte dann das Double statt der Zusage |
| S3 — IAM- und Prozesstabellen fest in `MemoryRecordStore` | kein Leser, Vertragstabellen bleiben | `blf-testing` kennte IAM-Tabellen (nach `SPEC-107` ausgeschlossen); wächst mit jeder Tabelle und driftet gegen die Ressource |

A2 trägt mit dem geringsten Zusatz: Die Doubles bleiben Testgerüst, ihr Vertragslauf bleibt unverändert, und keine
Regel von a-check bekommt einen neuen Pfad. S1 bindet das Double an dieselbe Deklaration wie den Adapter; S2 spart den
Leser, öffnet aber genau die Lücke, die Nr. 1 a) schließen soll.

## Konsequenzen

- Positiv: Die Logikfälle von `open-iam-identity` und `open-iam-access` können in ihren eigenen Test-Task ziehen,
  ohne Docker und gestempelt; die Prozess- und Engine-Fälle gewinnen Tabellen mit `datetime` und `uuid` über
  denselben Speicher. Ein Unterschied zwischen Double und PostgreSQL in Ordnung, Grenze oder Index wird ein roter
  Vertragsfall statt eines grünen Unit-Falls.
- Positiv: `PERS-CT-14` kann den Teilvermerk „ohne den Typ uuid“ verlieren, sobald die Probe `uuid` führt.
- Negativ: Der Klassenpfad der IAM-Tests enthält `blf-testing` und `snakeyaml-engine`; jede Änderung an `blf-testing`
  lässt deren Test-Tasks neu fahren.
- Negativ: Die Integrationseinheit des Persistenzadapters fährt die Probetabellen mit; ihre DDL-Fixture wächst.
- Akzeptiertes Negativ: a-check prüft die Test-Fixtures nicht, wie heute die Testquellen. Die Doubles hängen allein
  von `blf-api` ab, und die Kante in die Fixtures ist nur als Testkante zulässig; eine Schichtverletzung dort erreicht
  keinen produktiven Klassenpfad.
- Folgepflicht: Die Schärfungen unter `Schärft:` landen mit dem Slice, der Ort und Satzspeicher baut; der
  Satzspeicher kann vor der Kante kommen.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target |
|---|---|---|
| a-check, `shapes` | Die Build-Dateien der vier IAM-Anwendungsmodule lassen zusätzlich allein `testImplementation(testFixtures(project(":blf-testing")))` zu; jede andere Konfiguration mit `testFixtures` ist ein Befund. `blf-testing` lässt das Plugin, `testFixturesImplementation(libs.snakeyaml.engine)` und die Anweisung nach Nr. 5 zu. | `make architecture-check` |
| a-check, Beispiele | Je geänderter Zeile ein Beispiel, das genau sie trifft, nach [ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md), darunter `implementation(testFixtures(project(":blf-testing")))` in einem IAM-Anwendungsmodul | `make architecture-fixtures` |
| Vertragslauf | `RecordStoreContract` über die Probe-Deklaration gegen das Double; je Form eine Mutation (`Defect`), die einen Fall rot färbt; eine Deklaration mit einer Form ohne Probe scheitert beim Laden | `make test`, `make contract-test` |
| Vertragslauf, Adapter | dieselben Fälle und Probetabellen gegen PostgreSQL; Gleichheit der Deklaration vor dem ersten Fall | `make integration-test-blf-persistence-postgresql` |
| solid-check | `SOLID-ZEIT-01` mit der Zone nach Nr. 5, Beispiel in `src/testFixtures/` | `make solid-check`, `make solid-fixtures` |

## Re-Evaluierungs-Trigger

- Ein Kern- oder ein IAM-Modul führt einen Leser des neutralen Schemaformats ohne Fremdbibliothek; dann ersetzt er
  `snakeyaml-engine` im Testkit.
- Ein Kern-Modul soll seine Unit-Fälle im eigenen Test-Task fahren; dann wird die Kante nach Nr. 2 a) für Kern-Module
  neu gewogen.
- Gradle nimmt das Plugin `java-test-fixtures` oder das Herausnehmen von Varianten aus einer Komponente weg, oder das
  Testkit soll Doubles als öffentliche Hilfsartefakte für Anwender liefern.
- Ein drittes Mal weist das Double eine Form ab, die ein Modul deklariert; dann wird die Liste der Probeformen neu
  geschnitten.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-12 | Proposed | [slice-404](../planning/done/wave-012-teststufen/slice-404-gebundene-doubles-fuer-die-iam-anwendungsmodule.md) |
| 2026-12-12 | Accepted durch den Menschen, Testkante für alle vier IAM-Anwendungsmodule | — |
| 2026-12-12 | Trigger „drittes Mal abgewiesen“ geprüft: zwei Abweisungen, nicht erreicht; Schlüssel allein aus `tenant_id` als Probe nach Nr. 4 | [slice-406](../planning/done/wave-012-teststufen/slice-406-einzelsatz-tabellen-im-satzspeicher-und-faelle-von-identity.md) §4 |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
