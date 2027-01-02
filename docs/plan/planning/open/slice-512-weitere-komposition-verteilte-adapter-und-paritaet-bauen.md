# Slice slice-512: Weitere Komposition, verteilte Adapter und Parität bauen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-007-kompositionen](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) Boundary, Negative ·
[LH-FA-08](../../../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung) Boundary ·
[LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) Negative ·
[LH-FA-11](../../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen) Happy, Boundary, Negative
·
[LH-FA-15](../../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) Boundary
·
[LH-FA-20](../../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln) Happy ·
[LH-FA-22](../../../../spec/lastenheft.md#lh-fa-22--end-to-end-tests-für-die-kompositionen-des-nachweises) Happy,
Boundary, Negative ·
[LH-FA-23](../../../../spec/lastenheft.md#lh-fa-23--wiederanlauf--sicherheits--release--und-mandantentrennungs-e2e)
Happy, Boundary, Negative ·
[LH-FA-27](../../../../spec/lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-weitere-kompositionen) Happy ·
[LH-QA-03](../../../../spec/lastenheft.md#lh-qa-03--observability-und-datenschutz) ·
[LH-QA-08](../../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) d) ·
[LH-QA-09](../../../../spec/lastenheft.md#lh-qa-09--betrieb-in-einem-jvm-prozess-ohne-verteilte-infrastruktur) ·
[LH-QA-10](../../../../spec/lastenheft.md#lh-qa-10--betriebsmodellübergreifende-konformität) ·
[LH-QA-14](../../../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler) ·
[LH-QA-15](../../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene) ·
[LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) ·
[LH-QA-22](../../../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen) ·
[LH-QA-24](../../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e) ·
[LH-QA-33](../../../../spec/lastenheft.md#lh-qa-33--reproduzierbare-pseudonymisierungs-e2e) ·
[LH-QA-40](../../../../spec/lastenheft.md#lh-qa-40--nachweis-der-autorisierung) ·
[ADR-0055](../../adr/0055-messaging-port-ohne-produktvorgabe.md),
[ADR-0058](../../adr/0058-dauerhaftigkeit-versandter-ereignisse-im-broker.md),
[ADR-0005](../../adr/0005-opentelemetry-collector.md),
[ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md),
[ADR-0253](../../adr/0253-ein-test-am-ganzen-je-komposition.md)

**Berührte Spec-Stellen:** `SPEC-014` · `SPEC-015` · `SPEC-016` · `SPEC-017` · `SPEC-018` · `SPEC-019` · `SPEC-028` ·
`SPEC-031` · `SPEC-034` · `SPEC-083` · `SPEC-084` · `SPEC-085` · `SPEC-086` · `SPEC-089` · `SPEC-097` · `SPEC-098` ·
`SPEC-102` · `SPEC-117` · `SPEC-129` · `SPEC-130` · `SPEC-131` · `SPEC-132` · `SPEC-155` · `SPEC-170` · `SPEC-175` ·
`SPEC-176` · `SPEC-177` · `SPEC-184` — gelesen, nicht geändert; Träger dieser Stellen nach slice-491 (Klasse Produkt
nach [ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4). Eine Änderung ist ein
eigener Schritt des Architects.
Träger nach
[slice-492](../done/wave-015-restabdeckung/slice-492-positionen-der-spezifikation-ab-spec-200-ohne-nachweis-traegern-zuordnen.md)
(Klasse Produkt nach [ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4): `SPEC-209`
· `SPEC-215` · `SPEC-216` · `SPEC-217` · `SPEC-218` · `SPEC-219` · `SPEC-221` · `SPEC-228` · `SPEC-234` · `SPEC-242` ·
`SPEC-252` · `SPEC-261` · `SPEC-274` · `SPEC-275` · `SPEC-282` · `SPEC-283` · `SPEC-287` · `SPEC-298` · `SPEC-303` ·
`SPEC-307` · `SPEC-317` · `SPEC-322` · `SPEC-327` · `SPEC-328` · `SPEC-329` · `SPEC-330` · `SPEC-331` · `SPEC-332` ·
`SPEC-334` · `SPEC-335` · `SPEC-342` · `SPEC-344` · `SPEC-351` · `SPEC-367` · `SPEC-380` · `SPEC-396` · `SPEC-397` ·
`SPEC-398` · `SPEC-405` · `SPEC-406` · `SPEC-407` · `SPEC-410` · `SPEC-414` · `SPEC-415` · `SPEC-422` · `SPEC-426` ·
`SPEC-427` · `SPEC-430` · `SPEC-431` · `SPEC-432` · `SPEC-466` · `SPEC-467` · `SPEC-485` · `SPEC-488` · `SPEC-490` ·
`SPEC-496` · `SPEC-508` · `SPEC-535` — gelesen, nicht geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-17.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Eine weitere Komposition der Referenzanwendung mit Messaging-Adapter, Prozess-Adapter, Driving Adapter und
Telemetrie läuft; die Konformitäts- und E2E-Suiten laufen gegen sie und die Basiskomposition mit Ergebnis-Diff.
Die weitere Komposition übernimmt E2E-042 aus
[slice-768](../done/slice-768-nachholen-nach-verspaetetem-ereignis-am-kern-belegen.md)
und die zweite Ausführung von SEC-05 aus
[slice-290](../done/slice-290-engine-limits-und-fehlerdaten-am-laufzeiteinstieg-binden.md).

**Herkunft:**
[slice-490](../done/wave-015-restabdeckung/slice-490-positionen-des-lastenhefts-ohne-nachweis-traegern-zuordnen.md)
ordnet diesem Slice die Positionen in **Bezug** zu (Klasse Produkt nach
[ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4); dort steht je Position der
Grund.

**Gemeinsamer REST-Adapter:** Für den Rollenfall bindet die weitere Komposition den Adapter aus
[slice-813](slice-813-rest-adapter-der-basiskomposition-am-laufenden-dienst-pruefen.md). Sie übernimmt
dessen Vertragstests am verteilten Dienst. Die übrigen REST-Pfade und der Ergebnisvergleich bleiben hier.
Die Fälle zum Betrieb des ersten Dienstes in
[slice-814](slice-814-befristete-rolle-am-laufenden-dienst-belegen.md) ersetzen keinen Paritätsbeleg.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Release-Gates über die Läufe — sie trägt slice-513.
- E2E-Szenarien der Basiskomposition, die §2 nicht nennt — sie tragen slice-456 bis slice-458, slice-463,
  [slice-707](slice-707-objekte-mandanten-und-pseudonyme-im-e2e-belegen.md) bis
  [slice-713](slice-713-zielobjekte-aus-anwendungstypen-bauen.md),
  [slice-751](slice-751-schema-vergleich-und-policy-grundfaelle-im-e2e-belegen.md) bis
  [slice-761](slice-761-bestandsaufnahme-im-e2e-belegen.md) und die Slices, die den Gegenstand bauen.
- Positionen anderer Träger — die Zuordnung in
  [slice-490](../done/wave-015-restabdeckung/slice-490-positionen-des-lastenhefts-ohne-nachweis-traegern-zuordnen.md) §3
  nennt sie; ein hier mitgebauter Fall einer fremden Position ändert ihren Träger nicht.
- Keine Änderung des Lastenhefts — ein Kriterium, das kein Satz trägt, geht als Spec-Lücke an den Architect (§4).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] Messaging-, Prozess- und Telemetrie-Adapter haben Hauptcode; die weitere Komposition initialisiert mit ihnen.
      `ProvisioningOrderPort` hat eine Umsetzung in `src/main`; kein anderer Slice baut sie. Die REST-Positionen
      `SPEC-218`, `SPEC-219` und `SPEC-405` sind über ihn und über `UndeterminedValuePort` erreichbar, den
      [slice-583](slice-583-bestaetigen-unbestimmter-berechneter-werte-bauen.md) vorher gebaut und mit Urheberzuordnung,
      Schutzprüfungen und Wiederholung belegt hat. Für `ProvisioningOrderPort` sind die übernommenen Zellen aus
      §3 belegt. Ebenso ist `SPEC-981` über den `ArchiveMarkConfirmationPort` aus
      [slice-591](slice-591-uebergaben-zu-fehlerhaften-vermerken-bestaetigen.md) erreichbar; zum Port des Betreibers aus
      [slice-590](slice-590-werkzeug-des-betreibers-fuer-fehlerhafte-vermerke-bauen.md) führt kein Weg (`SEC-531` (b)).
- [ ] Konformitäts-, Vertrags- und E2E-Suiten laufen gegen beide Kompositionen; eine Abweichung macht den Lauf
      rot, und `make architecture-check` hält die Grenzen der Adapter der weiteren Komposition.
      Der `distributed`-Runner fährt E2E-042 mit dem Fixture aus 768, gebundenem Messaging-Adapter, aktivem Modell
      und angehaltenem Consumer. Bei geändertem Eingabewert und entfernter gelesener Relation, mit vorhandener und
      zuvor entfernter abgelaufener Outbox-Zeile, entstehen die Aufträge aus den offenen Einträgen genau einmal.
      Die Werte sind neu berechnet und das Recht entfällt. Nach Consumerstart enden die späten Ereignisse mit
      `CAUSES_MISSING` ohne Prozessstart. Der Laufbericht enthält beide Ausgänge. Der Runner übernimmt das Format aus
      [slice-768](../done/slice-768-nachholen-nach-verspaetetem-ereignis-am-kern-belegen.md) §3 unverändert:
      `scenario.schema.json`, `command` oder `fault` mit den dort genannten Aktionen und dieselbe Prüfung. Braucht ein
      weiteres Szenario mehr, ergänzt er Schema und Prüfung gemeinsam. Für SEC-05 bindet die weitere Komposition
      dieselben fünf Engine-Grenzen wie 290. Sie führt die dortigen Fixtures (a)–(f) nach SPEC-057 Anm. 1/2 aus und
      vergleicht (a)–(c), (e) und (f) mit der Basiskomposition, einschließlich Fehlercode, benannter Grenze und
      unverändertem Zustand gemäß Orakel. (d) belegt hier gesondert `EVALUATION_TIMEOUT` ohne Teilmutation oder
      Outbox-Effekt. Im Paritätslauf liegt `maxDuration` oberhalb der Testfrist; ein Timeout dort ist `ERROR` (Exit 2,
      SPEC-043 d)). Die bestandenen Fälle des Vergleichs und die gesonderten Timeout-Belege je Komposition tragen die
      LH-Tags ihrer geprüften Aussagen. Der Runner fährt die Ausfallfälle `RCV-E2E-001` bis `RCV-E2E-007` nach
      `SPEC-488` ohne Eingriff, mit dem gemeinsamen Orakel und den beiden Gegenproben aus §3; ihre Tags nennen
      [LH-QA-08](../../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) d).
      Nach [ADR-0253](../../adr/0253-ein-test-am-ganzen-je-komposition.md) startet allein
      `GanzerWegDistributedTest` in `make e2e-distributed` das Ganze: Start bis `READY`, ein Weg über jeden Service,
      Broker und Workflow-Engine, Wiederanlauf, Beenden und die Ausfallfälle nach `SPEC-488`. Ein Fall hält die
      Bausteine der Wurzel gegen die Schritte des Wegs. Alle übrigen Fälle und Szenarien laufen gegen Ausschnitte.
      `SOLID-E2E-01` kennt die Wurzel der weiteren Komposition und die Startklassen ihrer Services, und
      `make e2e-report` endet mit Exit 1, wenn der Test am Ganzen fehlt oder nicht bestanden ist.
      Bericht und erzeugte Matrix belegen für M4 die Engine-Grenzen aus
      [LH-FA-15](../../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz)
      Boundary und [LH-QA-14](../../../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler).
- [ ] Jede Position aus **Bezug** und jede Stelle aus **Berührte Spec-Stellen** hat mindestens einen bestandenen
      Fall, dessen `@spec`-Tag sie mit Kennung und, bei einer Position des Lastenhefts, mit Kriterium nennt
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md)) und der ihren
      Wortlaut prüft; die mit `make spec-abdeckung` neu erzeugte
      [Matrix](../../../developer/spec-abdeckung.md#ohne-nachweis) führt keine von ihnen mehr unter „Ohne Nachweis“.

### Abnahme- und Closure-Pflichten

- [ ] Verbindungen `broker`, `workflow-engine`, `otlp` und `rest-inbound`: TLS nach `SPEC-267` Nr. 1 b) und c)
      über die Umsetzung aus [slice-717](slice-717-tls-profil-bauen-und-am-keycloak-connector-durchsetzen.md),
      Einstellungen aus [slice-718](slice-718-tls-abweichungen-einstellen-berichten-und-auditieren.md); `SEC-17` (k),
      (q), (t) und (s) am Broker sind belegt. Die Datenhaltung liefert
      [slice-723](slice-723-datenhaltung-mit-dem-gemeinsamen-tls-profil.md) vorher. Bei einer Zerlegung übernimmt jeder
      Teil seine Verbindung.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] Obergrenze der Abweisungen am Aussteller über beide Wege (`SPEC-352` Nr. 7): `SEC-113` und `E2E-056` laufen in
      beiden Kompositionen, `SEC-112` und `SEC-114` zusätzlich in der weiteren.
- [ ] **E2E-Szenarien:** `E2E-009`, `E2E-012`, `E2E-015`, `E2E-016`, `E2E-045`, `E2E-047`, `E2E-048`, `E2E-051`,
      `E2E-052`, `MSG-E2E-001` bis `MSG-E2E-011` (je mit NATS und Kafka), `START-E2E-001` bis `START-E2E-004` (je mit
      Spring Boot und Micronaut), `PRC-E2E-001`, `GOV-E2E-039`, `PROV-E2E-002`, `PROV-E2E-003`, `PROV-E2E-009`,
      `PROV-E2E-016`, `PROV-E2E-017`, `PSEUDO-E2E-013` laufen vollständig in den Kompositionen, die ihr Wortlaut nennt;
      dazu aus `PSEUDO-E2E-004` und `PSEUDO-E2E-016` der REST-Teil samt den Abfragearten Teiltext, Bereich, Muster und
      Sortierung; den Teil am Driving Port trägt
      [slice-797](../done/slice-797-objekte-nach-gleichem-wert-auswaehlen.md). Jeder
      Teilfall hat einen Fall mit roter Mutation; sein `@spec`-Tag nennt die Kennung. §3 führt je Teilfall eine Zelle,
      bevor der Slice nach `in-progress/` geht. Zu `PROV-E2E-017` gehört die Kontofreigabe über `releasableTargets` und
      `confirmAccountRelease` (`SPEC-483` Nr. 9 und Nr. 10) mit Berechtigung, zweiter Person und Audit;
      `ProvisioningOrderPort` führt beide, und kein anderer Slice baut sie.
- [ ] **Security-Fälle:** `SEC-07`, `SEC-08`, `SEC-66`, `SEC-71`, `SEC-72` (je mit NATS und Kafka) und `SEC-110` laufen
      vollständig in der weiteren Komposition, `SEC-76` und `SEC-96` in beiden. Jeder Teilfall hat einen Fall mit roter
      Mutation; sein `@spec`-Tag nennt die Kennung.
- [ ] **`SEC-18`** (`SPEC-057`) läuft in beiden Kompositionen und an jedem dann gebauten Connector, mit den Zellen SW-2
      und SW-3 aus §3; sein `@spec`-Tag nennt die Kennung.
- [ ] **`SEC-29`** (`SPEC-057`): (a) bis (g) laufen auch in der weiteren Komposition, der Teil von (f) über die
      Schnittstelle mit der Zelle LR-1 aus §3; der `@spec`-Tag nennt die Kennung.
- [ ] **`SEC-79` und `SEC-130` bis `SEC-134`** (`SPEC-057`) laufen vollständig auch in der weiteren Komposition; den
      Aufbau liefern
      [slice-820](../done/slice-820-attributfragen-an-jede-policy-und-leserecht-vor-dem-aendern.md) und
      für `SEC-133` und `SEC-134`
      [slice-822](../open/slice-822-pruefung-am-lesbaren-bestand-und-vorhanden-allein-unter-dem-genannten-typ.md),
      die erweiterten Schritte von `SEC-134`
      [slice-826](slice-826-leserecht-des-moduls-an-ausgeschlossenen-relationsarten.md).
- [ ] **`SEC-24`** (`SPEC-057`): (a) bis (d) und (f) laufen auch in der weiteren Komposition, (d) dazu über die
      Schnittstelle nach `SPEC-252` mit der Zelle RF-1 aus §3; der `@spec`-Tag nennt die Kennung.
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
| `blf/adapters/driven/blf-messaging-kafka/src/`, `blf-messaging-nats/src/` | neu | Messaging-Adapter |
| `blf/adapters/driven/blf-process-temporal/src/` | neu | Prozess-Adapter |
| `blf/adapters/driven/blf-observability-otel/src/` | neu | Telemetrie |
| `blf/adapters/driving/blf-spring-boot-starter/src/`, `blf-micronaut/src/` | neu | Driving Adapter |
| `tests/e2e/` | update | Weitere Fixtures im Format aus [slice-768](../done/slice-768-nachholen-nach-verspaetetem-ereignis-am-kern-belegen.md) |
| `referenzanwendung/src/`, `repo.mk` | update | Weitere Komposition und ihre Targets, `distributed`-Runner für E2E-042 und die SEC-05-Fälle aus 290. |
| `GanzerWegDistributedTest` im Projekt der weiteren Komposition | neu | der Test am Ganzen; das Kubernetes-Deployment (`SPEC-088`) fährt dieselbe Klasse in seiner Umgebung |
| `tools/repo/solid/`, `harness/sensors/solid-check.md`, `tools/repo/e2e-report.sh` | update | `SOLID-E2E-01` für die weitere Wurzel mit Beispielen; der Bericht verlangt beide Tests am Ganzen |
| `docs/developer/spec-abdeckung.md` | update | Matrix mit `make spec-abdeckung` aus dem geprüften Stand neu erzeugt |

**Übernommene Zellen zu `ProvisioningOrderPort`**; `PROV-E2E-003` läuft mit `RETRIES_EXHAUSTED` und mit
`TRANSPORT_NOT_SECURED` nach dem Vertrag aus
[slice-722](../done/slice-722-gemeinsame-wiederaufnahme-nach-gescheiterter-transportabsicherung.md), der vorher
in `done/`
liegt:

| Zelle | Aufbau | Erwartung | Rote Mutation |
|---|---|---|---|
| A-9, Wiederaufnahme (aus slice-315, Code-Review Teil B, F-4) | Auftrag am verwalteten Konto, dessen Abgleichswert eine fremde Ausnehmung trifft; der Entzug ist wirksam, der Rest nicht geschrieben, Zustand `QUARANTINED` mit `SCOPE_VIOLATION`; danach `RESUME` durch eine berechtigte Person | `PROVISIONING_RESUME_REJECTED`, der Auftrag bleibt `QUARANTINED`, die Abweisung ist im Audit, kein weiterer Zielaufruf | `RESUME` prüft den Fehlercode nicht bzw. nimmt `SCOPE_VIOLATION` auf |
| M, verworfen und neu gestellt ([LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) „Boundary (Löschumfang, Auftrag zu einem anderen Objekt)“, vierter Lauf) | Identität M mit Auftrag in `QUARANTINED`, der sie aus einer Gruppe nimmt; das Quellobjekt der Gruppe wird gelöscht, danach `DISCARD` und `RENEW`, je regulär und nach einem Restore; an einem Ziel mit Gruppenklasse | M ist im Ziel nicht mehr Mitglied, die Gruppe besteht, kein Auftrag von M trägt ihre externe Kennung | neuer Auftrag übernimmt die Entzüge aus dem verworfenen statt aus Positivliste und Istzustand |
| SW-1, Sammel-Wiederaufnahme (aus slice-722, Plan-Review P-1) | `PROV-E2E-003`: `resumeTarget` an einem Ziel mit je einem Auftrag mit `RETRIES_EXHAUSTED` und mit `TRANSPORT_NOT_SECURED` und je einem überholten mit jedem der beiden Gründe | Je aufgenommenem Auftrag genau ein `PROVISIONING_DECISION` mit `RESUMED`, und der nächste Lauf liest zuerst den Istzustand. Je überholtem Auftrag eines mit `REJECTED`; die Antwort nennt ihn mit `PROVISIONING_RESUME_REJECTED`, kein Zielaufruf | Ereignis fehlt bei `TRANSPORT_NOT_SECURED`; Abweisung ohne Ereignis; anderer Code; Aufruf schreibt vor dem Lesen |
| SW-2, Teilberechtigung (`SEC-18`, aus slice-722, Verifikation V-1) | `resumeTarget` an einem Ziel mit mehreren Aufträgen in `QUARANTINED`; der Principal darf nur einen Teil davon entscheiden | Berechtigte Aufträge `RESUMED`. Jeder übrige bleibt `QUARANTINED`, Versuchszähler unverändert, keine Zielwirkung, ein `PROVISIONING_DECISION` mit `REJECTED` | Berechtigung nur einmal für das Ziel statt je Auftrag geprüft; ganzer Aufruf abgewiesen; Abweisung ohne Ereignis |
| SW-3, ohne Berechtigung (`SEC-18`, aus slice-722, Verifikation V-1) | `RESUME`, `DISCARD` und `resumeTarget`, je durch einen Principal ohne Berechtigung für einen der Aufträge | `ACCESS_DENIED`; jeder Auftrag bleibt `QUARANTINED`, Versuchszähler unverändert, keine Zielwirkung, `PROVISIONING_DECISION` mit `REJECTED` erfasst | Prüfung entfällt, je Handlung; Abweisung ohne Ereignis |

Voraussetzungen: für A-9 slice-315 in `done/`, für M
[slice-577](slice-577-zuordnungen-der-auftraege-als-stellen-der-abbildungsversion-fuehren.md) und ein Connector mit
Gruppenklasse aus slice-501, slice-502 oder slice-503 in `done/`.

**Rückführung über die Schnittstelle** (`SPEC-252`, Stufe E2E); Voraussetzung:
[slice-168](../done/slice-168-szenarien-der-rueckfuehrung-mit-dem-kern-und-im-e2e.md) in `done/`:

| Zelle | Aufbau | Erwartung | Rote Mutation |
|---|---|---|---|
| RF-1 (`SEC-24` (d)) | O1 und O2 desselben Typs mit je zwei rückführbaren Attributen und vier verschiedenen Klartexten, die der Anfordernde alle lesen darf; für ihn eine Freigabe für O1 mit dem ersten Attribut und eine für O2 mit beiden, beide `APPROVED`; `POST /v1/reidentification-requests/{grantId}/execute` für die erste, die Anfrage nennt zusätzlich O2 und das zweite Attribut | allein der Klartext des ersten Attributs von O1; das Ereignis nennt O1 und das erste Attribut; die Freigabe für O2 bleibt `APPROVED` | der Adapter übernimmt Objekt oder Attribut aus der Anfrage |

**Gleichheitsauswahl und Leserechte über die Schnittstelle** (`SPEC-025`, `SPEC-238` Nr. 3 c), `SPEC-057`, Stufe E2E);
Voraussetzung: [slice-304](../done/slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md) und
[slice-798](../done/slice-798-mandantenkontext-und-mandantengrenze-im-e2e-belegen.md) in `done/`:

| Zelle | Aufbau | Erwartung | Rote Mutation |
|---|---|---|---|
| GA-1 (`SPEC-025`) | `GET /v1/objects` mit einem Suchwert, den der Adapter nicht nach dem Datentyp des Attributs bilden kann, und mit unbekanntem Attribut; je ohne und mit Leserecht | ohne Leserecht `ACCESS_DENIED`, in beiden Fällen gleich; mit Leserecht `SCHEMA_VALIDATION_FAILED` für den nicht bildbaren Wert, `ACCESS_DENIED` für das unbekannte Attribut | der Adapter weist den Wert ab, bevor der Port die Rechte prüft |
| LR-1 (`SEC-29` (f)) | fünf Principals nach Anm. 7: `GET /v1/types` ohne `schema.read`; `GET /v1/objects` mit den Auswahlen aus (f); die Sammel-Wiederaufnahme mit SW-2 | nach Anm. 8 (f); der Canary fehlt überall | die Prüfung von `schema.read` entfällt; der Cursor zählt nicht lesbare Treffer |

**Zellen zu Ausfall und Rückkehr** (`SPEC-488`, `make e2e-distributed`, Stufe E2E). Für jede gilt das gemeinsame Orakel
nach Nr. 3: Jeder Command mit Erfolgsantwort steht in Zustand, Audit und Outbox; jede Zeile ist versandt und hat je
Verbraucherrolle genau eine Wirkung; jeder Auftrag ist abgeschlossen; ein Command nach der Rückkehr gelingt. Der Runner
wartet auf Zustände statt auf feste Zeiten, ruft keine Wiederaufnahme, kein Verwerfen und keinen Betreiber-Eingang auf
und schreibt nicht in Datenhaltung, Broker oder Engine.

| Zelle | Ausfall | Zusätzliche Erwartung | Rote Mutation |
|---|---|---|---|
| `RCV-E2E-001` | je Service eine Instanz, nacheinander: vor dem Commit, nach dem Commit vor der Zustellung, während der Verarbeitung | ein Command ohne Antwort ist ganz oder gar nicht ausgeführt; die Wiederholung mit derselben `commandId` klärt das | Quittung vor dem Commit der Verarbeitung |
| `RCV-E2E-002` | Messaging-Broker, alle Knoten | Commands gelingen, ihre Zeilen bleiben bis zur Rückkehr ohne `sentAt`; keine Nachricht verworfen oder verschoben | `sentAt` ohne Bestätigung des Brokers gesetzt |
| `RCV-E2E-003` | Workflow-Engine, während Instanzen auf Timer und Ereignis warten und eine neue entsteht | alle fortgesetzt, ohne einen Versuch zu zählen | Ausfall der Engine als Versuch gezählt |
| `RCV-E2E-004` | Datenbank der Ablage; währenddessen endet eine Instanz und startet neu | laufende Instanzen bedienen weiter, Einträge werden nachgeschrieben; die neu gestartete bedient erst nach der Rückkehr, dann ohne Eingriff | Start ohne lesbare Ablage zugelassen |
| `RCV-E2E-005` | Identity Provider | im Ausfall abgewiesene Aufrufe wirken nicht; danach gelingen Aufrufe mit neuen Tokens | nicht prüfbares Token angenommen |
| `RCV-E2E-006` | Fake-Zielsystem mit Eigentumsnachweis, je ein anlegender und ein ändernder Aufruf offen | jeder Auftrag `VERIFIED` ohne manuelle Entscheidung, keine doppelte Wirkung im Ziel | Anlage ohne Prüfung des Eigentumsnachweises wiederholt |
| `RCV-E2E-007` | Empfänger der Telemetrie | Commands und Verarbeitung laufen weiter | Telemetriefehler an den Command weitergereicht |
| Gegenprobe 1 | ein Fall ist aus dem Lauf entfernt | der Lauf schlägt fehl | fehlender Fall gilt als bestanden |
| Gegenprobe 2 | ein Ereignis wird nach dem Commit verworfen | der Lauf schlägt fehl | Prüfung der Verbraucherwirkung ausgelassen |

**Verteilter Lauf übernommen am 2026-12-23:** Diese Szenarien verlangt die Spezifikation in beiden Kompositionen; in
der Basiskomposition tragen sie die genannten Slices, in der weiteren dieser: `SEC-53` (n) bis (p)
([slice-644](../done/slice-644-szenarien-zu-nicht-verwendeten-staenden-frueherer-schritte.md)),
`REG-E2E-003`, `-004` und
`-007` ([slice-645](../done/slice-645-regel-szenarien-zu-ausdruecken-und-paketen.md)), `REG-E2E-005` und `-006`
([slice-646](../done/slice-646-regel-szenarien-zu-fehlenden-werten-und-validierungen.md)), `REG-E2E-014`
([slice-706](slice-706-entzugswege-unter-validierungen-im-e2e-belegen.md)), `POL-E2E-046`
([slice-647](slice-647-gleichzeitige-aenderungen-zum-eigenen-vorteil-in-zielen.md)), `E2E-066`
([slice-539](slice-539-fachdomaenenunabhaengige-zugriffsentscheidung-mit-sicherheitsinformationen-und-auflagen.md);
liegt er beim Abschluss dieses Slice noch nicht in `done/`, fährt er den verteilten Lauf selbst).

Dazu kommen: `E2E-001`, `-006`, `-021` und `-036`
([slice-707](slice-707-objekte-mandanten-und-pseudonyme-im-e2e-belegen.md)), `E2E-031`, `-033` und `-034`
([slice-708](slice-708-objektbefehle-wiederholung-und-audit-ausfall-im-e2e-belegen.md)), `E2E-003`, `-008`, `-014` und
`-018` sowie `REG-E2E-001`, `-002`, `-008` und `-019`
([slice-709](slice-709-regelpaket-und-prozess-im-e2e-belegen.md)), `POL-E2E-002`, `-007`, `-008` und `-010`,
`PROV-E2E-001` und `PROV-E2E-020` ([slice-710](slice-710-policy-und-provisionierung-im-e2e-belegen.md)), `POL-E2E-012`
und `-013` ([slice-712](slice-712-berechtigungsmodell-der-installation-bauen.md)), `SUBJ-E2E-001`
([slice-713](slice-713-zielobjekte-aus-anwendungstypen-bauen.md)), `REG-E2E-020`
([slice-736](../done/slice-736-prozess-durch-ein-deklariertes-ereignis-beginnen.md)) und `POL-E2E-033`
([slice-737](../done/slice-737-prozesse-ohne-eigenen-vorteil-im-e2e-belegen.md), P3 in slice-296).

Außerdem wiederholt dieser Slice die Szenarien aus
[slice-751](slice-751-schema-vergleich-und-policy-grundfaelle-im-e2e-belegen.md) bis
[slice-761](slice-761-bestandsaufnahme-im-e2e-belegen.md), soweit der Katalog sie in beiden Kompositionen verlangt,
ebenso `QUE-E2E-010` und `QUE-E2E-011` ([slice-460](slice-460-iam-quellenloeschung-mit-sperrvermerken-anbinden.md)) und
`LC-E2E-001` und `LC-E2E-003`
([slice-554](slice-554-attribute-loeschen-und-verwaltungsrollen-im-keycloak-connector-bauen.md)). Allein hier laufen die
zwei parallelen Worker aus `LC-E2E-010` und der REST-Teilfall aus `GOV-E2E-031`. `GOV-E2E-039` braucht den
`ProvisioningOrderPort`, ebenso die Handlungen an Aufträgen aus `GOV-E2E-020` und `GOV-E2E-021`.

**Gesperrter Mandant am Broker:** [slice-744](slice-744-nachrichten-eines-gesperrten-mandanten-ruhen-lassen.md) baut das
Ruhen beider Rollen und liegt vorher in `done/`. Hier laufen `MSG-E2E-011` und der verteilte Teil von `SEC-92`.

**Auf der Zustellung im Prozess aufgesetzt:**
[slice-711](slice-711-zustellung-im-prozess-ohne-messaging-adapter-bauen.md) baut die Zustellung an Verbraucher nach
`SPEC-492` und liest das Merkmal der Installation; wartende Instanzen setzt
[slice-735](../done/slice-735-wartende-prozessinstanzen-ohne-broker-nach-dem-commit-fortsetzen.md) fort. Dieser
Slice legt das
Merkmal an und entfernt es (Nr. 7 a), d) und e)), bindet Verbraucher neben dem Messaging-Adapter (Nr. 8) und belegt
`SEC-86`, `SEC-89`, `SEC-99` und `SEC-101`.

**Stempel je Testklasse.** `GanzerWegDistributedTest` und jede Klasse unter `make e2e-distributed` fährt in jedem Lauf:
Ergebnisse je Klasse übernehmen nach [slice-844](slice-844-aufzeichnung-in-jedem-lauf-einschalten.md) und
[slice-863](slice-863-zwei-gruppen-und-keycloak-mit-uebernahme.md) allein die zwei E2E-Targets der
Basiskomposition. Für die Integrationsklassen der neuen Adapter nennt der Planner vor `next` je Klasse Einheit, Eingang,
wechselnde Werte, Daten und Beleg; jede neue Einheit bekommt ihren Stempel.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Vor der verteilten Bindung:** Die erste REST-Strecke aus
[slice-813](slice-813-rest-adapter-der-basiskomposition-am-laufenden-dienst-pruefen.md)
liegt in `done/`. Bei der Zerlegung geht diese Bedingung allein an den Teil mit dem REST-Adapter.

**Start** (`next` → `in-progress`): [wave-007-kompositionen](../in-progress/roadmap.md#nächste-wellen) ist eröffnet,
[slice-514](slice-514-aufbewahrungsverfahren-berechtigungsabfragen-und-tls-pruefung-bauen.md) (`PolicyQueryPort` für
`SPEC-398`) und
[slice-583](slice-583-bestaetigen-unbestimmter-berechneter-werte-bauen.md) (`UndeterminedValuePort`)
liegen in `done/`, ebenso [slice-769](slice-769-feste-zuteilung-entfernen-und-keycloak-weg-unter-der-policy-fahren.md)
(`wave-017-natives-image`),
[slice-826](slice-826-leserecht-des-moduls-an-ausgeschlossenen-relationsarten.md)
(`SEC-134`),
[slice-744](slice-744-nachrichten-eines-gesperrten-mandanten-ruhen-lassen.md),
[slice-707](slice-707-objekte-mandanten-und-pseudonyme-im-e2e-belegen.md) bis
[slice-713](slice-713-zielobjekte-aus-anwendungstypen-bauen.md) und
[slice-751](slice-751-schema-vergleich-und-policy-grundfaelle-im-e2e-belegen.md) bis
[slice-761](slice-761-bestandsaufnahme-im-e2e-belegen.md) sowie
[slice-763](slice-763-angriffe-auf-commands-mandantengrenze-und-ablage-belegen.md) bis
[slice-766](slice-766-angriffe-auf-audit-kette-und-berechtigungsabfragen-belegen.md), und §3 nennt höchstens ein Modul
ohne Hauptcode; sonst zerlegt der Planner vorher, die Teile übernehmen die Positionen aus **Bezug**, und die
Zuordnungstabelle in slice-490 §3 zieht ihren Träger nach. Jeder Teil mit einem Adapter übernimmt dessen Szenarien
(`MSG-E2E`, `PRC-E2E`, `START-E2E`). Bei diesem Schnitt übernimmt der Teil für den gemeinsamen Runner ausdrücklich die
beiden Nachweise E2E-042 und SEC-05 mit allen Orakeln aus §2 sowie den Berichts- und LH-Matrixbelegen für M4. Der Teil
mit `ProvisioningOrderPort` trägt die übernommenen Zellen aus §3, der Teil mit den REST-Pfaden nach `SPEC-252` die Zelle
RF-1. Die Ausfallfälle `RCV-E2E-001` bis `RCV-E2E-007` mit beiden Gegenproben übernimmt ein Teil, der startet, wenn alle
Adapter der weiteren Komposition in `done/` liegen. Derselbe Teil baut `GanzerWegDistributedTest` mit der Regel und dem
Bericht dazu. Die Teile davor belegen ihre Szenarien gegen Ausschnitte und starten das Ganze nicht.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Datei-Tabelle in §3 wächst im Lauf um ein Modul ohne
  Hauptcode.
- `in-progress` → `open` (blockiert — Carveout?): Ein Kriterium aus **Bezug** verlangt einen Satz, den weder
  Lastenheft noch Spezifikation tragen; §6 nennt das Kriterium, und der Slice wartet auf die Entscheidung des
  Architects (beim Lastenheft auf den Change Request).

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Matrix des Closure-Stands führt keine Position aus **Bezug** unter „Ohne Nachweis“, die DoD ist bestätigt, und
die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Sechs Module ohne Hauptcode sind mehr, als ein Lauf trägt; der Start verlangt die Zerlegung (§4). — **Ausgang:** bei
  der Closure.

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

Entsteht bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice baut Adapter und eine Komposition.

**Vorgelagert — offene Beobachtungen sichten:** Beim Start gegen das [Register](../observations/README.md) zu
sichten; beim Anlegen gesichtet am 2026-12-17: `BEO-ALL/zusage-als-spec-luecke-gefuehrt` — ein Kriterium, das kein
Fall prüfen kann, wird erst als Spec-Lücke geführt, wenn kein Satz der Spezifikation es trägt.

Alle berührten Sub-Areas GF.
