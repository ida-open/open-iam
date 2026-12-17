# Slice slice-491: Positionen der Spezifikation bis SPEC-199 ohne Nachweis Trägern zuordnen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-015-restabdeckung](../wave-015-restabdeckung.md).

**Bezug:** [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) ·
[ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4 · die Stellen
`SPEC-001` bis `SPEC-199` der [Spezifikation](../../../../spec/specification.md) unter „Ohne Nachweis“ der
[Matrix](../../../developer/spec-abdeckung.md#ohne-nachweis); die Liste ergibt der Messbefehl in §3.

**Berührte Spec-Stellen:** — (gelesen, nicht geändert).

**Verantwortlich:** Claude · Zweig `slice-491`

**Autor:** Claude (Planner). **Datum:** 2026-12-17.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Jede Stelle der Spezifikation von `SPEC-001` bis `SPEC-199` unter „Ohne Nachweis“ der
[Matrix](../../../developer/spec-abdeckung.md#ohne-nachweis) bekommt genau einen Träger; am Planstand `0fef4057d`
sind es 148. Die Klassen und ihre Trägerform legt
[ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md)
Nr. 4 fest: Test, Produkt und Spec-Lücke mit einem Slice als Träger, Gate mit seinem Target, Verfahren mit der
Stelle, die die Handlung vorschreibt, und Zurückgezogen ohne Träger, mit Status. Ein Slice ist Träger erst, wenn seine
Datei die Stelle annimmt; fehlt einer, entsteht er per `cp` aus der Vorlage als Datei in `open/`. Target und Stelle
nennt die Tabelle mit Kennung; sie müssen bestehen. Die Form und
die Regeln der Zuordnung sind dieselben wie in
[slice-490](../done/slice-490-positionen-des-lastenhefts-ohne-nachweis-traegern-zuordnen.md); dessen Lerneintrag
gilt hier.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Fälle und kein Produktcode — die Träger bauen; dieser Slice ordnet nur zu (§6 der Welle).
- Keine Änderung der Spezifikation — eine Spec-Lücke bekommt einen Träger, der Wortlaut ändert sich erst dort.
- Keine Positionen des Lastenhefts und keine Stellen ab `SPEC-200` — sie tragen
  [slice-490](../done/slice-490-positionen-des-lastenhefts-ohne-nachweis-traegern-zuordnen.md) und
  [slice-492](../open/slice-492-positionen-der-spezifikation-ab-spec-200-ohne-nachweis-traegern-zuordnen.md).
- Keine Änderung der Matrix von Hand — `make spec-abdeckung` erzeugt sie; eine Stelle verlässt „Ohne Nachweis“ erst
  mit einem getaggten Fall.
- Keine neue Welle — ein neuer Produkt-Slice bekommt eine offene Welle oder eine Zeile unter „Nächste Wellen“ der
  [Roadmap](../in-progress/roadmap.md#nächste-wellen).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] Die Zuordnungstabelle in §3 führt je Stelle der Startmessung genau eine Zeile: Stelle, Klasse nach Nr. 4 der
      ADR, Träger als Link oder Kennung und Grund. Der Mengenvergleich der Liste aus dem Messbefehl mit
      der ersten Spalte der Tabelle ist in beide Richtungen leer; §7 nennt Befehl und Ergebnis.
- [ ] Jeder Slice als Träger nimmt seine Stellen an: Ein bestehender Slice nennt sie in **Berührte Spec-Stellen**
      und in seiner
      DoD; ein neuer Slice liegt per `cp` aus der Vorlage in `open/`, mit `Welle:` auf eine offene Welle oder eine
      Zeile unter „Nächste Wellen“. Ein Target (Gate) und eine vorschreibende Stelle (Verfahren) stehen mit Kennung
      in der Tabelle und bestehen.
- [ ] Eine Stelle der Klasse Spec-Lücke nennt den fehlenden Satz; trägt ein Satz sie schon, steht sie in einer
      anderen Klasse. Eine zurückgezogene Stelle nennt den Status, nicht einen Träger für einen Fall.

### Abnahme- und Closure-Pflichten

- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel.
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8); unabhängige Verifikation belegt die DoD.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| dieser Plan, §3 (Zuordnungstabelle) | update | Stelle, Klasse, Träger und Grund je Stelle |
| `docs/plan/planning/open/slice-*.md` (bestehende Träger) | update | Stelle in Berührten Spec-Stellen und in der DoD annehmen: [slice-247](../open/slice-247-connector-mapping-und-sichtbarkeitsfenster.md), [slice-290](../open/slice-290-engine-limits-und-fehlerdaten-am-laufzeiteinstieg-binden.md), [slice-303](../open/slice-303-entscheidungswirkungen-an-die-laufzeit-anbinden.md), [slice-501](../open/slice-501-scim-connector-als-provisionierungsziel-bauen.md) bis [slice-504](../open/slice-504-jdbc-connector-als-provisionierungsziel-bauen.md), [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) bis [slice-514](../open/slice-514-aufbewahrungsverfahren-berechtigungsabfragen-und-tls-pruefung-bauen.md) (zwölf Dateien) |
| `docs/plan/planning/open/` (neue Träger) | neu | Per `cp` aus der Vorlage, vier Dateien (Grenze 15): [slice-515](../open/slice-515-festlegungen-der-spezifikation-bis-spec-199-an-gebauten-pfaden-belegen.md) (Test), [slice-516](../open/slice-516-recalculateobject-und-ablage-der-architekturregeln-festlegen.md) (Spec-Lücke), [slice-517](../open/slice-517-drift-pruefung-und-seitenweises-lesen-des-zielbestands-bauen.md) und [slice-518](../open/slice-518-security-negativtests-mit-runner-fixtures-und-bericht-bauen.md) (Produkt) |
| [Roadmap](../in-progress/roadmap.md) „Nächste Wellen“ | — | Nicht geändert: Keiner der neuen Träger wird zu einem der wichtigsten Slices seiner Zeile |

**Startmessung.** Auf dem Stand von `main` nach dem letzten Merge:

```bash
make test && make spec-abdeckung
awk '/^## Ohne Nachweis/{f=1;next} /^## /{f=0} f && /^\| \[/' docs/developer/spec-abdeckung.md \
  | grep -o '^| \[SPEC-[0-9]*' | awk -F- '$2 < 200' > build/positionen-spec-bis-199.txt
wc -l < build/positionen-spec-bis-199.txt
```

Am Planstand `0fef4057d` zählt die eingecheckte Matrix 148 Stellen. Die Liste ist die Eingangsmenge der Tabelle;
Stellen, die bis zum Start in „Festlegungen mit Fällen“ wechseln, fallen heraus.

**Zuordnungstabelle.** Entsteht im Lauf, eine Zeile je Stelle, sortiert wie die Matrix:

| Stelle | Klasse | Träger | Grund |
|---|---|---|---|
| [SPEC-003](../../../../spec/specification.md#spec-003--domain-event) | Test | [slice-515](../open/slice-515-festlegungen-der-spezifikation-bis-spec-199-an-gebauten-pfaden-belegen.md) | `EventDraft` (`blf-api`) und `OutboxEventWriter` (`blf-engine`) schreiben den Umschlag mit `tenantId`, `eventId`, `type`, `aggregateId`, `aggregateVersion`, `occurredAt`, `correlationId` und `payload`; der Tag fehlt. |
| [SPEC-007](../../../../spec/specification.md#3-defaults-und-konstanten) | Test | [slice-515](../open/slice-515-festlegungen-der-spezifikation-bis-spec-199-an-gebauten-pfaden-belegen.md) | `RecalculationRunner` (`blf-engine`) führt `MAX_RECALC_ATTEMPTS = 8` und übergibt einen Auftrag ab dieser Zahl von Versuchen an `recoverExhausted`; der Tag fehlt. |
| [SPEC-010](../../../../spec/specification.md#4-fehler-codes-und-logging-felder) | Test | [slice-515](../open/slice-515-festlegungen-der-spezifikation-bis-spec-199-an-gebauten-pfaden-belegen.md) | `checkObjectWriteValues` in `EngineObjectWriter` (`blf-engine`) weist eine ungültige Instanz mit `SCHEMA_VALIDATION_FAILED` ab und nennt Feldpfad und Befund ohne Wert; der Tag fehlt. |
| [SPEC-013](../../../../spec/specification.md#4-fehler-codes-und-logging-felder) | Test | [slice-515](../open/slice-515-festlegungen-der-spezifikation-bis-spec-199-an-gebauten-pfaden-belegen.md) | `OrderStateMachine` (`open-iam-provisioning`) setzt einen Auftrag der Klasse `RETRYABLE` mit Backoff nach `RETRYABLE` und nach erschöpften Wiederholungen nach `QUARANTINED` mit `RETRIES_EXHAUSTED`; der Tag fehlt. |
| [SPEC-014](../../../../spec/specification.md#5-metriken-und-tracing-felder) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Metriken gibt es nicht; `blf-observability-otel` hat keinen Hauptcode. |
| [SPEC-015](../../../../spec/specification.md#5-metriken-und-tracing-felder) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Metriken gibt es nicht; `blf-observability-otel` hat keinen Hauptcode. |
| [SPEC-016](../../../../spec/specification.md#5-metriken-und-tracing-felder) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Metriken gibt es nicht; `blf-observability-otel` hat keinen Hauptcode. |
| [SPEC-017](../../../../spec/specification.md#6-externe-verträge) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Einen REST-Driving-Adapter gibt es nicht; kein Hauptcode bedient `/v1/`. |
| [SPEC-018](../../../../spec/specification.md#6-externe-verträge) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Einen REST-Driving-Adapter gibt es nicht; kein Hauptcode bedient `/v1/`. |
| [SPEC-019](../../../../spec/specification.md#6-externe-verträge) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | `SchemaQueryPort` ist gebaut; einen REST-Driving-Adapter, der ihn unter `/v1/types` anbietet, gibt es nicht. |
| [SPEC-020](../../../../spec/specification.md#6-externe-verträge) | Test | [slice-515](../open/slice-515-festlegungen-der-spezifikation-bis-spec-199-an-gebauten-pfaden-belegen.md) | `EngineObjectWriter` hängt `ObjectChanged.v2` mit der Objektkennung als Schlüssel an, `OutboxEventWriter` setzt `tenantId` in den Umschlag, `CalculationEvent` (`blf-engine`) liest das Ereignis; der Tag fehlt. |
| [SPEC-021](../../../../spec/specification.md#6-externe-verträge) | Spec-Lücke | [slice-516](../open/slice-516-recalculateobject-und-ablage-der-architekturregeln-festlegen.md) | Kein Hauptcode führt `RecalculateObject.v1`; die Neuberechnung läuft über Aufträge (`SPEC-004`). Fehlender Satz: was der Command trägt, wer ihn erzeugt und woran ein Fall ihn erkennt. |
| [SPEC-025](../../../../spec/specification.md#spec-025--framework-api-und-runtime) | Produkt | [slice-303](../open/slice-303-entscheidungswirkungen-an-die-laufzeit-anbinden.md) | `BusinessLogicRuntime` (`blf-api`) ist ein Interface ohne Umsetzung in `src/main`; `evaluate` und Simulation baut slice-303. `validate`: slice-302; `findByAttribute`: slice-305. |
| [SPEC-028](../../../../spec/specification.md#spec-028--konformitätsfixture) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | `ConformanceFixture` und `make conformance-check` gibt es nicht; der Konformitätslauf entsteht mit der weiteren Komposition. |
| [SPEC-029](../../../../spec/specification.md#spec-029--decision-trace) | Produkt | [slice-303](../open/slice-303-entscheidungswirkungen-an-die-laufzeit-anbinden.md) | `DecisionTrace` steht als Datentyp in `blf-api`; einen Einstieg, der ihn liefert, baut slice-303. Telemetrie ohne Werte: slice-512. |
| [SPEC-031](../../../../spec/specification.md#4-fehler-codes-und-logging-felder) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | `CONFORMANCE_TIMEOUT` setzt den Konformitätslauf voraus, den es nicht gibt. |
| [SPEC-032](../../../../spec/specification.md#4-fehler-codes-und-logging-felder) | Test | [slice-515](../open/slice-515-festlegungen-der-spezifikation-bis-spec-199-an-gebauten-pfaden-belegen.md) | `RulePackageCatalog` (`blf-catalog`) weist ein ungültiges Paket mit `RULE_PACKAGE_REJECTED` ab, `ModelViolations` (`blf-policy`) ein ungültiges Modell; der Tag fehlt. |
| [SPEC-033](../../../../spec/specification.md#spec-033--lokaler-driving-port) | Produkt | [slice-303](../open/slice-303-entscheidungswirkungen-an-die-laufzeit-anbinden.md) | `ObjectCommandPort` und `ObjectQueryPort` sind als lokale JVM-API gebaut; `BusinessLogicRuntime` hat keine Umsetzung in `src/main`. |
| [SPEC-034](../../../../spec/specification.md#spec-034--externe-commands-über-driving-adapter) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Versionierte Driving Adapter für externe Commands gibt es nicht; die Referenzanwendung ruft die Anwendungsfälle allein in der JVM. |
| [SPEC-035](../../../../spec/specification.md#spec-035--geschäftslogik-verbot-in-adaptern) | Verfahren | [`.harness/skills/reviewer.md`](../../../../.harness/skills/reviewer.md#klassifikation) §Klassifikation, „Regel, die kein Gate hält“ | Importe und verbotene Abhängigkeiten prüft `make architecture-check`; die kundenspezifische Entscheidung im Connector hält das Review, das die Stelle selbst verlangt. |
| [SPEC-039](../../../../spec/specification.md#spec-039--threat-record) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Pflichtfelder und Risikoakzeptanz der ThreatRecords prüft `make threat-model-check` (`SPEC-049`), das es nicht gibt. |
| [SPEC-040](../../../../spec/specification.md#spec-040--security-impact-record) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Security-Impact-Records liest `make threat-model-check` (`SPEC-049` Nr. 1 d)), das es nicht gibt; das Review nach `SPEC-114` bleibt Verfahren. |
| [SPEC-044](../../../../spec/specification.md#4-fehler-codes-und-logging-felder) | Test | [slice-515](../open/slice-515-festlegungen-der-spezifikation-bis-spec-199-an-gebauten-pfaden-belegen.md) | `PackageApprovals` (`blf-catalog`) und `RuleStands` (`blf-engine`) weisen Digest, Unterschrift und Schlüssel ohne Verifikation mit `RULE_PACKAGE_INTEGRITY_FAILED` ab; der Tag fehlt. |
| [SPEC-045](../../../../spec/specification.md#4-fehler-codes-und-logging-felder) | Test | [slice-515](../open/slice-515-festlegungen-der-spezifikation-bis-spec-199-an-gebauten-pfaden-belegen.md) | `PackageApprovals` (`blf-catalog`) weist fehlende Unterschrift, gleiche Person und gescheiterte Übernahme der Freigeberliste mit `RULE_PACKAGE_NOT_APPROVED` ab; der Tag fehlt. |
| [SPEC-046](../../../../spec/specification.md#4-fehler-codes-und-logging-felder) | Zurückgezogen | — (Status in der Zeile: „Keine eigene Festlegung; maßgeblich ist `SPEC-012`“, [SPEC-046](../../../../spec/specification.md#4-fehler-codes-und-logging-felder)) | Die Zeile sagt „Dieselbe Festlegung wie `SPEC-012`; die Kennung bleibt als Verweis bestehen“: Die Kennung bleibt vergeben, eine eigene Festlegung gibt es nicht (Nr. 4 f)). Den Fall trägt `SPEC-012`. |
| [SPEC-047](../../../../spec/specification.md#4-fehler-codes-und-logging-felder) | Produkt | [slice-290](../open/slice-290-engine-limits-und-fehlerdaten-am-laufzeiteinstieg-binden.md) | `Evaluator` (`blf-engine`) bricht mit `EVALUATION_BUDGET_EXCEEDED` und `limit` ab; Fehlerantwort und Decision Trace am Laufzeiteinstieg bindet slice-290. |
| [SPEC-048](../../../../spec/specification.md#4-fehler-codes-und-logging-felder) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Das Release-Gate, das `THREAT_MODEL_REVIEW_REQUIRED` meldet, gibt es nicht. |
| [SPEC-049](../../../../spec/specification.md#spec-049--security-review-gate) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | `make threat-model-check` gibt es nicht (`make help`). |
| [SPEC-050](../../../../spec/specification.md#spec-050--security-negativtests) | Produkt | [slice-518](../open/slice-518-security-negativtests-mit-runner-fixtures-und-bericht-bauen.md) | `make security-negative-test` gibt es nicht; einzelne SEC-Fälle tragen Fachslices. |
| [SPEC-051](../../../../spec/specification.md#spec-051--gemeinsamer-security-fixture-vertrag) | Produkt | [slice-518](../open/slice-518-security-negativtests-mit-runner-fixtures-und-bericht-bauen.md) | Fixture-Schema und `tests/security/fixtures/` gibt es nicht. |
| [SPEC-052](../../../../spec/specification.md#spec-052--security-test-harness-und-orakel) | Produkt | [slice-518](../open/slice-518-security-negativtests-mit-runner-fixtures-und-bericht-bauen.md) | Die Test-PKI liegt im Testkit (`TestPki`); Runner, Ausgangslage und Orakel der Security-Tests gibt es nicht. |
| [SPEC-053](../../../../spec/specification.md#spec-053--abdeckungsmatrix-der-kompositionen) | Produkt | [slice-518](../open/slice-518-security-negativtests-mit-runner-fixtures-und-bericht-bauen.md) | Die Läufe `embedded` und `distributed` der Security-Tests setzen Runner und weitere Komposition (slice-512) voraus. |
| [SPEC-054](../../../../spec/specification.md#spec-054--gate-stufen-und-exit-codes) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Gate-Lauf (Threat-Model-Referenzen, Fixture-Schema), Release-Kandidat und Release haben keine Prüfung; die Closure-Stufen halten die DoD nach `SPEC-542` Anm. 10 Nr. 6 und der Hook `.githooks/pre-push`. |
| [SPEC-055](../../../../spec/specification.md#spec-055--security-report-und-provenienz) | Produkt | [slice-518](../open/slice-518-security-negativtests-mit-runner-fixtures-und-bericht-bauen.md) | Security-Bericht nach `tests/security/report.schema.json` und Report-Checker gibt es nicht. |
| [SPEC-056](../../../../spec/specification.md#spec-056--risikoakzeptanz-und-ausnahmeregel) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | `RiskAcceptance`-Records prüft das Release-Gate, das es nicht gibt. |
| [SPEC-057](../../../../spec/specification.md#spec-057--security-testkatalog-und-erwartete-orakel) | Produkt | [slice-518](../open/slice-518-security-negativtests-mit-runner-fixtures-und-bericht-bauen.md) | Den Katalog führt der Runner der Security-Tests in den Läufen der Spalte „Lauf“; einzelne SEC-Fälle tragen Fachslices. |
| [SPEC-058](../../../../spec/specification.md#spec-058--abnahmekriterien-und-review-grenzen) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Security-Gates mit Bericht je Commit und dem Status `NOT_IMPLEMENTED` gibt es nicht. |
| [SPEC-059](../../../../spec/specification.md#spec-059--maven-artefaktkatalog-und-publikationsstatus) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Veröffentlichung und Release-Manifest gibt es nicht. |
| [SPEC-060](../../../../spec/specification.md#spec-060--bom-inhalt-und-auflösungsregeln) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | `blf-bom` gibt es nicht. |
| [SPEC-061](../../../../spec/specification.md#spec-061--modul-abhängigkeitsregeln) | Gate | `make architecture-check` ([Sensors](../../../../harness/README.md#sensors-feedback-gates)) | `make architecture-check` hält Kernverbote, Richtung der Adapter, Zyklen und die Kanten auf Test-Fixtures über die Allowlists der Build-Dateien; alle Module bauen in einem Build mit einer Engine. |
| [SPEC-062](../../../../spec/specification.md#spec-062--publikationsmetadaten-und-supply-chain) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Publikationsmetadaten, Lizenzangaben in POM, JAR und SBOM und `make publication-check` gibt es nicht. |
| [SPEC-063](../../../../spec/specification.md#spec-063--abi--und-versionierungsvertrag) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Einen ABI-Checker gibt es nicht. |
| [SPEC-064](../../../../spec/specification.md#spec-064--isolierte-verbraucher--und-conformance-tests) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Maven- und Gradle-Consumer und `make consumer-smoke` gibt es nicht. |
| [SPEC-065](../../../../spec/specification.md#spec-065--publikations--und-bom-gates) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | `make module-boundary-check`, `make bom-check`, `make api-compatibility-check`, `make consumer-smoke` und `make publication-check` gibt es nicht. |
| [SPEC-066](../../../../spec/specification.md#spec-066--negative-publikationsfixtures) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Die Prüfsuite der Publikation gibt es nicht; P-03 und P-04 laufen als Beispiele von `make architecture-fixtures`. |
| [SPEC-067](../../../../spec/specification.md#spec-067--sbom-manifest-und-artefaktzuordnung) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Release-Manifest und `make operator-guide-check` gibt es nicht. |
| [SPEC-068](../../../../spec/specification.md#spec-068--cyclonedx-sbom-vertrag) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | SBOM und `make sbom-check` gibt es nicht. |
| [SPEC-069](../../../../spec/specification.md#spec-069--aggregierte-release-sbom) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Die aggregierte SBOM gibt es nicht. |
| [SPEC-070](../../../../spec/specification.md#spec-070--vulnerability-license-policy) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Schwachstellen- und Lizenzprüfung gibt es nicht. |
| [SPEC-071](../../../../spec/specification.md#spec-071--ausnahme--und-risikoakzeptanzvertrag) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Ausnahmen der Supply Chain prüft `make supply-chain-check`, das es nicht gibt. |
| [SPEC-072](../../../../spec/specification.md#spec-072--provenance-und-signatur) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Provenance und Signatur des Release gibt es nicht. |
| [SPEC-073](../../../../spec/specification.md#spec-073--sbom-supply-chain-gates) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | `make sbom-check` und `make supply-chain-check` gibt es nicht. |
| [SPEC-074](../../../../spec/specification.md#spec-074--testorakel-und-maschinenlesbarer-bericht) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Der Bericht der Supply-Chain-Gates entsteht mit ihnen. |
| [SPEC-075](../../../../spec/specification.md#spec-075--architecture-rule-record) | Spec-Lücke | [slice-516](../open/slice-516-recalculateobject-und-ablage-der-architekturregeln-festlegen.md) | Regeln stehen als Zeilen in `SPEC-111` und `SPEC-082` und als Konfiguration von a-check; einen `ArchitectureRule`-Record gibt es nicht. Fehlender Satz: wo der Record abgelegt ist und welcher Lauf ihn liest. |
| [SPEC-076](../../../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check) | Gate | `make architecture-check` ([Sensors](../../../../harness/README.md#sensors-feedback-gates)) | `make architecture-check` hält Allowlists, Sollform, Schichtkanten und Sperrlisten nach a) bis h) (`.a-check.yml`); Logik im Typmodul (d), slice-075) und das Schreiben allein in `open-iam-access` (e)) hält das Review. |
| [SPEC-077](../../../../spec/specification.md#spec-077--solid-heuristik-und-review-record) | Gate | `make solid-check` ([Sensors](../../../../harness/README.md#sensors-feedback-gates)) | `make solid-check` hält Komplexität, Größe, Ausnahmen und Inline-Suppression; den `DesignReview` hält das Review des Slice (`SPEC-111`). |
| [SPEC-078](../../../../spec/specification.md#spec-078--port-contract-fixture) | Test | [slice-515](../open/slice-515-festlegungen-der-spezifikation-bis-spec-199-an-gebauten-pfaden-belegen.md) | Die Vertragsfälle liegen als Code im Testkit (`blf-testing`, etwa `ArchiveContracts`, `PolicyModelCompilerContract`) samt Isolationsfällen; `make contract-test` führt ihre Berichte zusammen. Der Tag fehlt. |
| [SPEC-079](../../../../spec/specification.md#spec-079--api-abi-kompatibilitätsvertrag) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | `make api-compatibility-check` gibt es nicht. |
| [SPEC-080](../../../../spec/specification.md#spec-080--architektur-ausnahmevertrag) | Gate | `make solid-check` ([Sensors](../../../../harness/README.md#sensors-feedback-gates)) | `make solid-check` blockiert abgelaufene und unvollständige Ausnahmen (`ARCH-NEG-06` in `make solid-fixtures`); `make architecture-fixtures` belegt Exit 2 bei `allow`. |
| [SPEC-082](../../../../spec/specification.md#spec-082--negative-architecture-fixtures) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Beispiele zu Importen, Zyklen und Kanten laufen in `make architecture-fixtures`, `ARCH-NEG-06` in `make solid-fixtures`; `ARCH-NEG-05` braucht `make api-compatibility-check`. Zonenregeln: slice-078. |
| [SPEC-083](../../../../spec/specification.md#spec-083--e2e-szenarioformat) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Das JSON-Fixtureformat unter `tests/e2e/` gibt es nicht; die E2E-Targets laufen als Kotlin-Szenarien der Basiskomposition. |
| [SPEC-084](../../../../spec/specification.md#spec-084--e2e-runner-und-orakel) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Ein Runner für beide Kompositionen setzt die weitere Komposition voraus. Orakel: slice-463. |
| [SPEC-085](../../../../spec/specification.md#spec-085--verbindlicher-framework-e2e-katalog) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Der Katalog läuft allein in der Basiskomposition. Szenarien: slice-456, slice-457. |
| [SPEC-086](../../../../spec/specification.md#spec-086--testumgebung-und-kompositionsmatrix) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Den Lauf `distributed` gibt es nicht. |
| [SPEC-088](../../../../spec/specification.md#spec-088--ci-stufen-make-targets-und-exit-codes) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | `make e2e-distributed`, `make e2e-conformance` und die Release-Stufen gibt es nicht; die Closure-Stufen halten die DoD nach `SPEC-542` Anm. 10 Nr. 6. |
| [SPEC-089](../../../../spec/specification.md#spec-089--e2e-reportvertrag) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | `make e2e-report` liest die Läufe der Basiskomposition; `runtime` `distributed` und der Paritätsreport setzen die weitere Komposition voraus. |
| [SPEC-090](../../../../spec/specification.md#spec-090--abgrenzung-und-abnahme) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | `make release-evidence-check` gibt es nicht. |
| [SPEC-091](../../../../spec/specification.md#spec-091--inbound-oidc-vertrauensgrenze) | Produkt | [slice-511](../open/slice-511-providerneutrale-authentisierung-bauen.md) | `blf-security-oidc` hat keinen Hauptcode. |
| [SPEC-092](../../../../spec/specification.md#spec-092--providerneutraler-securitycontext) | Produkt | [slice-511](../open/slice-511-providerneutrale-authentisierung-bauen.md) | `blf-security-oidc` hat keinen Hauptcode. |
| [SPEC-093](../../../../spec/specification.md#spec-093--provisioning-port-und-mapping) | Produkt | [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) | `ProvisioningTarget` (`open-iam-api`) führt `readState` und `apply`; `listAccounts` der Bestandsaufnahme fehlt im Port. Freigabe der Abbildung: slice-507. |
| [SPEC-096](../../../../spec/specification.md#spec-096--authentisierungs--und-connector-negativtests) | Produkt | [slice-511](../open/slice-511-providerneutrale-authentisierung-bauen.md) | `blf-security-oidc` hat keinen Hauptcode. |
| [SPEC-097](../../../../spec/specification.md#spec-097--keycloak-integrations-e2e) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | `make keycloak-e2e-embedded` läuft allein in der Basiskomposition. |
| [SPEC-098](../../../../spec/specification.md#spec-098--veröffentlichung-und-nachweise) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | `make keycloak-e2e-distributed` und `make keycloak-e2e-report` gibt es nicht; `make oidc-security-check` setzt slice-511 voraus. |
| [SPEC-099](../../../../spec/specification.md#spec-099--primärer-consumer-vertrag) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Die Kotlin-APIs sind gebaut; eine Java-Consumer-Anwendung gibt es nicht. |
| [SPEC-100](../../../../spec/specification.md#spec-100--iam-modulgrenzen) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Die Kanten der IAM-Module hält `make architecture-check`; `open-iam-governance` hat keinen Hauptcode (slice-508, slice-509), die Veröffentlichung nach `SPEC-110` gibt es nicht. |
| [SPEC-101](../../../../spec/specification.md#spec-101--bootstrap-in-der-jvm-der-anwendung) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Die Basiskomposition verdrahtet lokal und meldet fehlende Ports mit `PORT_NOT_CONFIGURED`; `make embedded-smoke` und die Anwenderdokumentation des Release gibt es nicht. |
| [SPEC-102](../../../../spec/specification.md#spec-102--weitere-komposition-und-remote-api) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Weitere Komposition und Remote-API gibt es nicht. |
| [SPEC-103](../../../../spec/specification.md#spec-103--iam-bom-und-publikation) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | `open-iam-bom` gibt es nicht. |
| [SPEC-105](../../../../spec/specification.md#spec-105--library-first-e2e-oracle) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | `make library-first-e2e` gibt es nicht. |
| [SPEC-106](../../../../spec/specification.md#spec-106--dependency--sbom--und-security-gates) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | `make dependency-check` gibt es nicht. |
| [SPEC-107](../../../../spec/specification.md#spec-107--blf-modulmatrix) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Die Kanten hält `make architecture-check`; die Veröffentlichung jeder Zeile gibt es nicht. |
| [SPEC-108](../../../../spec/specification.md#spec-108--publikationsinvarianten) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Release-Train und BOM gibt es nicht. |
| [SPEC-109](../../../../spec/specification.md#spec-109--oidc--und-keycloak-artefakte) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Veröffentlichung und BOM-Aufnahme von `blf-security-oidc` gibt es nicht; den Adapter baut slice-511. |
| [SPEC-110](../../../../spec/specification.md#spec-110--iam-artefaktmatrix) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Die Veröffentlichung der IAM-Artefakte gibt es nicht. |
| [SPEC-111](../../../../spec/specification.md#spec-111--solid-regelmatrix) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | `SOLID-SUP-01`, `SOLID-EXC-01` und `SOLID-ZEIT-01` hält `make solid-check`, `SOLID-DIP-01` `make architecture-check`; `SOLID-API-01` braucht `make api-compatibility-check`. |
| [SPEC-112](../../../../spec/specification.md#spec-112--threat-model-scope-assets-datenflüsse-und-trust-boundaries) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Die Tabellen liest `make threat-model-check` (`SPEC-049`), das es nicht gibt. |
| [SPEC-113](../../../../spec/specification.md#spec-113--stride-risikoregister) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Das Register liest `make threat-model-check` (`SPEC-049`), das es nicht gibt. |
| [SPEC-114](../../../../spec/specification.md#spec-114--security-review-prozess) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Nr. 4 ist das Release-Gate nach `SPEC-049`, das es nicht gibt; Nr. 1 bis 3 und 5 sind das Verfahren selbst. |
| [SPEC-115](../../../../spec/specification.md#spec-115--supply-chain-flüsse-und-risikoregister) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Flüsse und Register der Supply Chain liest das Release-Gate, das es nicht gibt. |
| [SPEC-116](../../../../spec/specification.md#spec-116--supply-chain-negativtestorakel) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Die Negativtests der Supply Chain gibt es nicht. |
| [SPEC-117](../../../../spec/specification.md#spec-117--keycloak-integrations-e2e-szenarien-und-harness) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | `make keycloak-e2e-embedded` führt Szenarien der Basiskomposition; die weitere Komposition fehlt. Orakel: slice-463. |
| [SPEC-118](../../../../spec/specification.md#spec-118--library-first-verifikation-und-iam-consumer-e2e) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | IAM-Consumer-E2E gegen veröffentlichte Artefakte gibt es nicht. |
| [SPEC-121](../../../../spec/specification.md#spec-121--geschlossene-mengen-und-ergebnisstatus) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Die Positivlisten sind je Stelle gebaut; Ergebnisstatus, Pflichtläufe je Release und Lieferumfang setzen die Release-Kette voraus. |
| [SPEC-122](../../../../spec/specification.md#spec-122--logische-komponenten) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Die Komponenten laufen in der Basiskomposition in einem Prozess; die Lieferung aller Ziele (c)) prüft die Release-Kette. Connectoren: slice-501 bis slice-506. |
| [SPEC-127](../../../../spec/specification.md#spec-127--bestätigung-der-defaults) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Nr. 2 (feste Werte der Gates) setzt die Release-Gates voraus. Nr. 1: Engine-Grenzen slice-290, Abweisung fester OIDC-Schlüssel slice-511. |
| [SPEC-129](../../../../spec/specification.md#spec-129--transportabbildung-der-fehlercodes) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Einen REST-Driving-Adapter gibt es nicht. |
| [SPEC-130](../../../../spec/specification.md#spec-130--metrik-namensräume) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Metriken gibt es nicht; `blf-observability-otel` hat keinen Hauptcode. |
| [SPEC-131](../../../../spec/specification.md#spec-131--trace--und-span-felder) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | `TraceContext` steht als Port in `blf-api`; Spans und die Weitergabe des Trace-Kontexts baut der Telemetrie-Adapter. |
| [SPEC-132](../../../../spec/specification.md#spec-132--telemetrie-export) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Den OTLP-Export gibt es nicht; `blf-observability-otel` hat keinen Hauptcode. |
| [SPEC-133](../../../../spec/specification.md#6-externe-verträge) | Test | [slice-515](../open/slice-515-festlegungen-der-spezifikation-bis-spec-199-an-gebauten-pfaden-belegen.md) | `KeycloakTarget` (`open-iam-connector-keycloak`) setzt `ProvisioningTarget` gegen die Admin REST API um und ist in der Basiskomposition verdrahtet; die Integrationseinheit läuft gegen die per Digest fixierte Testinstanz. Der Tag fehlt. |
| [SPEC-134](../../../../spec/specification.md#6-externe-verträge) | Produkt | [slice-511](../open/slice-511-providerneutrale-authentisierung-bauen.md) | `blf-security-oidc` hat keinen Hauptcode. |
| [SPEC-136](../../../../spec/specification.md#spec-136--zielbild-der-gates) | Verfahren | [`AGENTS.md`](../../../../AGENTS.md#4-quality-gates) §4, „Kein Target nennen, das im Makefile nicht existiert“ | Die Stelle legt fest, dass die Spezifikation den Soll-Zustand beschreibt; dass ein Dokument kein Target nennt, das es nicht gibt, hält das Review. |
| [SPEC-140](../../../../spec/specification.md#spec-140--paginierung-des-zielbestands) | Produkt | [slice-517](../open/slice-517-drift-pruefung-und-seitenweises-lesen-des-zielbestands-bauen.md) | `KeycloakTarget` liest bei der Suche nur die erste Seite (`first=0`, `max=100`); Vollinventar und seitenweises Lesen bis zum Ende gibt es nicht. |
| [SPEC-142](../../../../spec/specification.md#spec-142--scim-operationen-abgleich-und-paginierung) | Produkt | [slice-501](../open/slice-501-scim-connector-als-provisionierungsziel-bauen.md) | `open-iam-connector-scim` hat keinen Hauptcode. |
| [SPEC-143](../../../../spec/specification.md#spec-143--scim-fehlerklassen) | Produkt | [slice-501](../open/slice-501-scim-connector-als-provisionierungsziel-bauen.md) | `open-iam-connector-scim` hat keinen Hauptcode. |
| [SPEC-144](../../../../spec/specification.md#spec-144--ldap-operationen-abgleich-paginierung-und-verweise) | Produkt | [slice-502](../open/slice-502-ldap-connector-als-provisionierungsziel-bauen.md) | `open-iam-connector-ldap` hat keinen Hauptcode. |
| [SPEC-145](../../../../spec/specification.md#spec-145--ldap-fehlerklassen) | Produkt | [slice-502](../open/slice-502-ldap-connector-als-provisionierungsziel-bauen.md) | `open-iam-connector-ldap` hat keinen Hauptcode. |
| [SPEC-146](../../../../spec/specification.md#spec-146--cloud--und-infrastruktur-ziele-gegenstand-rechte-und-abgleich) | Produkt | [slice-503](../open/slice-503-connectoren-der-cloud-und-infrastruktur-ziele-bauen.md) | Die Connectoren der Cloud- und Infrastruktur-Ziele haben keinen Hauptcode. |
| [SPEC-147](../../../../spec/specification.md#spec-147--cloud--und-infrastruktur-ziele-fehlerklassen) | Produkt | [slice-503](../open/slice-503-connectoren-der-cloud-und-infrastruktur-ziele-bauen.md) | Die Connectoren der Cloud- und Infrastruktur-Ziele haben keinen Hauptcode. |
| [SPEC-148](../../../../spec/specification.md#spec-148--jdbc-abbildung-anweisungen-transaktion-und-paginierung) | Produkt | [slice-504](../open/slice-504-jdbc-connector-als-provisionierungsziel-bauen.md) | `open-iam-connector-jdbc` hat keinen Hauptcode. |
| [SPEC-149](../../../../spec/specification.md#spec-149--jdbc-fehlerklassen) | Produkt | [slice-504](../open/slice-504-jdbc-connector-als-provisionierungsziel-bauen.md) | `open-iam-connector-jdbc` hat keinen Hauptcode. |
| [SPEC-150](../../../../spec/specification.md#spec-150--connector-artefakte-und-abhängigkeitsregeln-der-zielfamilien) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Die Abhängigkeitsregeln hält `make architecture-check` (`ARCH-NEG-10`); Veröffentlichung, SBOM und BOM-Aufnahme der Connectoren gibt es nicht. |
| [SPEC-151](../../../../spec/specification.md#spec-151--scim-integrations-e2e-szenarien) | Produkt | [slice-501](../open/slice-501-scim-connector-als-provisionierungsziel-bauen.md) | Der SCIM-Connector und seine Integrations-E2E fehlen. |
| [SPEC-152](../../../../spec/specification.md#spec-152--ldap-integrations-e2e-szenarien) | Produkt | [slice-502](../open/slice-502-ldap-connector-als-provisionierungsziel-bauen.md) | Der LDAP-Connector und seine Integrations-E2E fehlen. |
| [SPEC-153](../../../../spec/specification.md#spec-153--cloud--und-infrastruktur-integrations-e2e-szenarien) | Produkt | [slice-503](../open/slice-503-connectoren-der-cloud-und-infrastruktur-ziele-bauen.md) | Die Connectoren der Cloud- und Infrastruktur-Ziele und ihre Integrations-E2E fehlen. |
| [SPEC-154](../../../../spec/specification.md#spec-154--jdbc-integrations-e2e-szenarien) | Produkt | [slice-504](../open/slice-504-jdbc-connector-als-provisionierungsziel-bauen.md) | Der JDBC-Connector und seine Integrations-E2E fehlen. |
| [SPEC-155](../../../../spec/specification.md#spec-155--harness-gates-und-nachweise-der-zielfamilien) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | E2E-Targets je Familie gibt es allein für Keycloak in der Basiskomposition. Connectoren: slice-501 bis slice-506. |
| [SPEC-156](../../../../spec/specification.md#spec-156--bedrohungsregister-der-provisionierungsziele) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Das Register liest `make threat-model-check` (`SPEC-049`), das es nicht gibt. |
| [SPEC-157](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-511](../open/slice-511-providerneutrale-authentisierung-bauen.md) | `blf-security-oidc` hat keinen Hauptcode. |
| [SPEC-158](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-511](../open/slice-511-providerneutrale-authentisierung-bauen.md) | `blf-security-oidc` hat keinen Hauptcode. |
| [SPEC-159](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-511](../open/slice-511-providerneutrale-authentisierung-bauen.md) | `blf-security-oidc` hat keinen Hauptcode. |
| [SPEC-160](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-517](../open/slice-517-drift-pruefung-und-seitenweises-lesen-des-zielbestands-bauen.md) | `KeycloakTarget.PAGE_SIZE` ist 100, fest und nur für die erste Seite; eine konfigurierbare Seitengröße gibt es nicht. |
| [SPEC-161](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-247](../open/slice-247-connector-mapping-und-sichtbarkeitsfenster.md) | `DesiredStateRecorder` und `OrderProcessor` (`open-iam-provisioning`) kennen `visibilityWindow`; die Antwort des Connectors und der Default bindet slice-247. |
| [SPEC-167](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Das Supply-Chain-Gate mit Snapshot gibt es nicht. |
| [SPEC-168](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Die Signatur des Release gibt es nicht. |
| [SPEC-169](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Die SBOM gibt es nicht. |
| [SPEC-170](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Den Digest pinnt die Compose-Datei (`make compose-pin-check`); einen Bericht mit Linie und Quelle (`make keycloak-e2e-report`, `SPEC-098`) gibt es nicht. |
| [SPEC-171](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-511](../open/slice-511-providerneutrale-authentisierung-bauen.md) | `blf-security-oidc` hat keinen Hauptcode. |
| [SPEC-173](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-290](../open/slice-290-engine-limits-und-fehlerdaten-am-laufzeiteinstieg-binden.md) | `maxDuration` und `EVALUATION_TIMEOUT` haben keinen Produktpfad; den Laufzeitschutz bindet slice-290. |
| [SPEC-175](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Konformitäts-, E2E- und Security-Läufer mit dieser Deadline gibt es nicht. Security-Läufer: slice-518. |
| [SPEC-176](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Ein Zustands-Polling der Testläufer mit diesem Backoff gibt es nicht. |
| [SPEC-177](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Bereitschaft von Testinstanzen und Deployment-Smoke mit dieser Deadline gibt es nicht. |
| [SPEC-178](../../../../spec/specification.md#3-defaults-und-konstanten) | Gate | `make solid-check` ([Sensors](../../../../harness/README.md#sensors-feedback-gates)) | `make solid-check` liest `allowedComplexity: 15` aus `tools/repo/solid/detekt.yml`; `make solid-fixtures` belegt die Überschreitung. |
| [SPEC-179](../../../../spec/specification.md#3-defaults-und-konstanten) | Gate | `make solid-check` ([Sensors](../../../../harness/README.md#sensors-feedback-gates)) | `make solid-check` liest `allowedLines: 60` je Funktion aus `tools/repo/solid/detekt.yml`; `make solid-fixtures` belegt die Überschreitung. |
| [SPEC-180](../../../../spec/specification.md#3-defaults-und-konstanten) | Gate | `make solid-check` ([Sensors](../../../../harness/README.md#sensors-feedback-gates)) | `make solid-check` liest `allowedLines: 600` je Klasse aus `tools/repo/solid/detekt.yml`; `make solid-fixtures` belegt die Überschreitung. |
| [SPEC-182](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-517](../open/slice-517-drift-pruefung-und-seitenweises-lesen-des-zielbestands-bauen.md) | Eine Drift-Prüfung mit `DRIFT_DETECTED` gibt es nicht; `DRIFT_CHECK` steht als Art der Hintergrundarbeit ohne Umsetzung. |
| [SPEC-183](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-517](../open/slice-517-drift-pruefung-und-seitenweises-lesen-des-zielbestands-bauen.md) | Eine Drift-Prüfung gibt es nicht; `DRIFT_CHECK` steht als Art der Hintergrundarbeit ohne Umsetzung. |
| [SPEC-184](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | Keycloak-Connector und Archivadapter setzen TLS 1.2 als Untergrenze; Issuer (slice-511) und eingehende Verbindungen des REST-Driving-Adapters fehlen. Prüfung der Einstellung: slice-514. |
| [SPEC-188](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Die Lastmessung nach `SPEC-203` gibt es nicht. |
| [SPEC-189](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Die Lastmessung nach `SPEC-203` gibt es nicht. |
| [SPEC-190](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | `make skalierungsmessung` misst ohne Schwelle und ohne Release-Nachweis. |
| [SPEC-191](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-514](../open/slice-514-aufbewahrungsverfahren-berechtigungsabfragen-und-tls-pruefung-bauen.md) | `AuditRetention` hat keine Umsetzung in `src/main`. |
| [SPEC-192](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-514](../open/slice-514-aufbewahrungsverfahren-berechtigungsabfragen-und-tls-pruefung-bauen.md) | `AuditRetention` hat keine Umsetzung in `src/main`. |
| [SPEC-194](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Ausnahmen und Risikoakzeptanzen prüft das Release-Gate, das es nicht gibt. |
| [SPEC-195](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Die Schwachstellenprüfung gibt es nicht. |
| [SPEC-196](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Die Lizenzprüfung gibt es nicht. |
| [SPEC-197](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Die Nachbewertung veröffentlichter SBOMs gibt es nicht. |
| [SPEC-198](../../../../spec/specification.md#3-defaults-und-konstanten) | Produkt | [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) | Die Signaturprüfung gegen den Vertrauensanker gibt es nicht. |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-490](../done/slice-490-positionen-des-lastenhefts-ohne-nachweis-traegern-zuordnen.md) liegt in `done/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Zuordnung braucht mehr als 15 neue Träger-Dateien —
  jeder trägt den vollen Prozess; der Planner teilt dann nach Abschnitten der Spezifikation. Die Zahl steht in der
  Datei-Tabelle in §3.
- `in-progress` → `open` (blockiert — Carveout?): Die Entscheidung von slice-485 legt keine Klasse fest, in die eine
  Stelle fällt; dann braucht sie eine Folge-Entscheidung.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Der Mengenvergleich aus §2 ist leer, jeder Slice als Träger nimmt seine Stellen an, die DoD ist bestätigt, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Eine Stelle führt mehrere Nummern oder Anmerkungen mit verschiedenen Trägern; eine Zeile je Stelle reicht dann
  nicht. Der Lauf teilt die Zeile nach Nummer und nennt jede. — **Ausgang:** entfallen. Keine Zeile ist geteilt; eine
  gemischte Stelle nimmt wie in slice-490 die Klasse des Teils, der zuletzt vollständig wird, und der Grund nennt die
  übrigen Teile mit ihren Trägern (etwa `SPEC-076`, `SPEC-082`, `SPEC-127`).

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

**Mengenvergleich (Implementer-Lauf, Zweig `slice-491`).** Die Startmessung aus §3 lief auf dem Stand `e1bb8d1f4`
(`make test` und `make spec-abdeckung` mit Exit 0, 488 Festlegungen ohne Nachweis, Matrix unverändert) und ergab 148
Stellen. Befehl, aus dem Wurzelverzeichnis:

```bash
sed 's/^| \[//' build/positionen-spec-bis-199.txt | sort > build/s491-soll.txt
awk '/^\*\*Zuordnungstabelle/{f=1} /^## 4/{f=0} f' docs/plan/planning/*/slice-491-*.md \
  | grep -o '^| \[SPEC-[0-9]*' | sed 's/^| \[//' | sort > build/s491-ist.txt
comm -3 build/s491-soll.txt build/s491-ist.txt | wc -l
uniq -d build/s491-ist.txt | wc -l
```

Ergebnis: 148 Tabellenzeilen; `comm -3` gibt 0 Zeilen aus (in beide Richtungen leer), `uniq -d` 0 (keine Stelle
doppelt). Klassen: Test 10, Produkt 126, Gate 7, Verfahren 2, Spec-Lücke 2, Zurückgezogen 1.

**Träger.** Vier neue Träger liegen per `cp` aus der Vorlage in `open/`: slice-515 (Test, zehn Stellen), slice-516
(Spec-Lücke an den Architect, `SPEC-021` und `SPEC-075`), slice-517 (Produkt, Drift-Prüfung und seitenweises Lesen)
und slice-518 (Produkt, Security-Negativtests). Zwölf bestehende Träger nehmen ihre Stellen in **Berührte
Spec-Stellen** und in der DoD an: slice-247, slice-290, slice-303, slice-501 bis slice-504, slice-510 bis slice-514.
Die Klasse Test steht nur, wo der Grund einen gelesenen Produktpfad in `src/main` nennt; Gate nur mit einem Target
aus `harness/README.md` §Sensors, das die Festlegung hält; ein nicht bestehendes Target führt zur Klasse Produkt
(Lerneintrag aus slice-490).

Entsteht im Übrigen bei der Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen
in **jedem** Slice-Plan — sie hängen weder am Modus noch am Slice-Typ. Bedingt
ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt Planungsdokumente,
keinen Code.

**Vorgelagert — offene Beobachtungen sichten:** Das [Register](../observations/README.md) ist am 2026-12-17
gesichtet. Treffer:

- `BEO-ALL/zusage-als-spec-luecke-gefuehrt` (offen, 2×) — Prüfpunkt der Klasse Spec-Lücke (§2); ein drittes
  Auftreten macht den Eintrag zur Lücke mit eigenem Slice.
- `BEO-ALL/abgleich-ohne-vollstaendigkeit` (offen, 2×) — die Vollständigkeit hält der Mengenvergleich in §2, nicht
  die Durchsicht.
- `BEO-ALL/zuordnung-nach-position-statt-gegenstand` (offen, 1×) — der Träger folgt dem, was die Stelle festlegt,
  nicht dem Abschnitt, in dem sie steht.
- `BEO-ALL/trigger-nennt-slice-der-ihn-nicht-traegt` (verkörpert) — deshalb nimmt jeder Träger seine Stellen in der
  eigenen Datei an.

Alle berührten Sub-Areas GF.
