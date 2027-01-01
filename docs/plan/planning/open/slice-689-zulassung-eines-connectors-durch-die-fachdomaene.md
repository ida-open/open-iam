# Slice slice-689: Zulassung eines Connectors durch die Fachdomäne

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:** [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), i), j) ·
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) ·
[ADR-0199](../../adr/0199-zulassung-eines-connectors-durch-die-fachdomaene.md)

**Berührte Spec-Stellen:** `SPEC-674` Nr. 3 g) · `SPEC-677` Nr. 2 a) 6. (1), (2) und (4) · `SPEC-678` Nr. 1 und Nr. 2 ·
`SPEC-679` Nr. 2 und Nr. 3 · `SPEC-202` Nr. 6 · `SPEC-681` · `ARC-223` · `SPEC-682` (`PRV-CT-181`, `PRV-CT-182` zur
Bindung des Vertrags, `PRV-CT-183`, `PTC-CT-06` zur beigelegten Beschreibung, `SEC-535` zur Sperre)

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Eine Fachdomäne sperrt einen Connector für die ganze Installation. Er erhält danach weder Aufruf noch
Zugangsdaten, und vor der ersten Zulassung läuft kein Code von ihm. Nach dem Ende der Sperre laufen die Aufträge von
selbst weiter.

**Herkunft:** einer von neununddreißig Teilen des bisherigen
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md), am 2026-12-23 mit
[ADR-0199](../../adr/0199-zulassung-eines-connectors-durch-die-fachdomaene.md) angelegt. Er liegt nach slice-657 und
slice-658: Erst dort entsteht die Session aus der Zuordnung des Betreibers, und erst dort zählt ein öffnendes Löschen
als Erweiterung. So bleiben die Fälle ungeteilt. Der Operator hat Schnitte als Planung freigegeben, nicht den Bau.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- `ConnectorAdmission`, `AdmissionBinding`, `DeferredConnector` und `lockId` als Typen —
  [slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md).
- Antwort `UNAVAILABLE` nach einer früheren, `outageLimit`, Zeitgrenze und Ausnahme aus `admit` (`PRV-CT-182`) —
  [slice-690](slice-690-ausfall-der-quelle-fuer-zulassungen.md).
- `AdmissionBinding` für `iam` und dessen leere `lockId` —
  [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) (U-69); hier allein der `DeferredConnector`
  für `iam` (ZU-21).
- Quelle des Betreibers selbst: Sie liegt außerhalb der Datenhaltung und dieses Repositories; hier entstehen der Vertrag
  und die Betreiberpflicht in der Dokumentation.
- Schutz vor Code, der schon geladen ist — nicht vorgesehen
  ([ADR-0199](../../adr/0199-zulassung-eines-connectors-durch-die-fachdomaene.md)).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Sperre:** Frage vor jedem Aufruf, Folge am Auftrag und Kennung der Sperre; ZU-1 bis ZU-12 sind grün, ihre
      Mutationen rot.
- [ ] **Späte Erzeugung:** `DeferredConnector` und beigelegte Beschreibung; ZU-13 bis ZU-21 sind grün, ihre Mutationen
      rot.
- [ ] **Dokumentation:** Die Anwender- und die Betreiberdokumentation nennen, dass eine Sperre auch Entzüge anhält, was
      der Betreiber dann am Ziel tut, wie die Quelle zu führen ist und wann ein Neustart ohne den Connector nötig ist.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
      Jeder Satz und jeder Teilfall der Fallkennungen hat eine Zelle oder einen anderen Slice, der ihn auch nennt.
- [ ] Bestand: Die Fälle aller vorigen Teile bleiben grün, auch U-69 aus slice-660. Den Übergangsfall „Zulassung bis
      slice-689“ aus slice-541 ersetzen ZU-1 und ZU-21; „Fall → Ziel“ nennt ihn (`make umzugsbilanz`).
- [ ] Mutationen aus §3 auf committetem Stand in einer Wegwerfkopie, je mit dem Fall, der rot wird.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von
      `main` in den Zweig.
- [ ] Der Signaturstand der Ports ist unverändert (`make port-signaturen-check`).
- [ ] Der Slice ändert die Schleife in der Komposition: Der Implementer fährt vor dem Review einmal zusätzlich
      `make e2e-embedded`; die Läufe an der Closure bleiben geschuldet.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, fährt
      die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure jedes E2E-Target nacheinander auf
      dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review;
      unabhängige Verifikation belegt die DoD.
- [ ] Doku-Update für die geänderten öffentlichen Verträge (§3).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md` §Was ist eine Sub-Area?

Die Pfade in `blf-provisioning` legen
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) und slice-839 an, die in
`blf-provisioning-api` legen [slice-824](../in-progress/slice-824-connector-vertrag-der-provisionierungsbibliothek.md)
und slice-541 an; vor `next/` wird die Tabelle gegen den Bestand gelesen.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-provisioning/`, `blf-provisioning.yaml` <!-- d-check:ignore (geplante Datei) -->, DDL der Integration | update | Frage vor der Session und in `beforeWrite`, Stand je Instanz, Folge am Auftrag, `lockId`; Bindung je Fachdomäne, einmalige Erzeugung und Vergleich der Beschreibung |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContract.kt` <!-- d-check:ignore (geplante Datei) --> | update | `PRV-CT-181`, `PRV-CT-183`; Bindung des Vertrags aus `PRV-CT-182` |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContractTest.kt` <!-- d-check:ignore (geplante Datei) --> | update | Lauf gegen Bibliothek, Beispiel-Fachdomäne und Fake-Connector |
| `iam/application/open-iam-provisioning/src/test/kotlin/io/github/pt9912/openiam/iam/provisioning/ProvisioningLibraryContractTest.kt` <!-- d-check:ignore (geplante Datei) --> | update | IAM-Anschluss für ZU-21 |
| Connector-Vertrag des Testkits der Bibliothek und sein Lauf gegen den Fake-Connector | update | `PTC-CT-06`: beigelegte Beschreibung gegen `descriptor()` |
| `docs/user/eigenen-adapter-schreiben.md`, `docs/user/ressourcen-provisionieren.md` <!-- d-check:ignore (geplante Datei) -->, Betreiberanleitung der Release-Dokumentation | update | dritter Liefer-Punkt |
| `harness/README.md` §Sensors, `docs/developer/spec-abdeckung.md` | update | Neue Fälle in `make contract-test`; Matrix neu erzeugt |

Träger B ist der Vertragslauf der Bibliothek mit Beispiel-Fachdomäne und Fake-Connector in `make test`, C der
Connector-Vertrag am Fake-Connector in `make contract-test`; der Fake-Connector trägt je Mutation den Fehler. I ist der
IAM-Anschluss.

**Sperre** (`SPEC-677` Nr. 2 a) 6.; die Quelle antwortet `DENIED` mit L1; Bindungen im aktiven Mandanten A und im
gesperrten B, je ein offener Entzug, in A auch eine Schutzmaßnahme und eine Erweiterung):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| ZU-1 Kein Aufruf | B, `PRV-CT-181` | In A kein Aufruf und keine Session, auch nicht für den Entzug; Code, Grund `CONNECTOR_NOT_ADMITTED` und L1 am Auftrag; `openOrders` nennt Code und Grund (`PRV-CT-70`, fünfter Auftrag, bis hier gestellt in slice-656) | Session entsteht vor der Frage; Entzug läuft trotz `DENIED` |
| ZU-2 Kein Versuch, keine Sperre | B, `PRV-CT-181` | `RETRYABLE`, `attempts` und `readRetries` gleich über mehr als `PROVISIONING_MAX_READ_RETRIES` Übernahmen; die Ressource ist nicht gesperrt | Zählt einen Versuch; eine lesende Wiederholung; sperrt die Ressource |
| ZU-3 Audit und Meldung | B, `PRV-CT-181` | Je Auftrag ein Ereignis, dazu einmal `PROTECTIVE_MEASURE_BLOCKED`, alle mit L1; keine Metrik nennt L1 | `lockId` fehlt am Auftragsereignis; an der Meldung; Metrik nennt sie |
| ZU-4 Bestandslauf | B, `PRV-CT-181` | `INCOMPLETE` mit demselben Code und L1, kein Aufruf | `list` fragt nicht; `lockId` fehlt am Bestandslauf |
| ZU-5 Andere Kennung | B, `PRV-CT-181` | L2 statt L1: genau ein weiteres Ereignis je Auftrag. Ohne `lockId`: wie ZU-1, das Feld leer | Vergleich mit dem letzten Versuch lässt `lockId` aus |
| ZU-6 Reaktivierter Mandant | B, `PRV-CT-181` | B wird aktiv: wie ZU-1, ohne Nachtrag | Zulassung hängt am Mandanten |
| ZU-7 Restore | B, `PRV-CT-181` | Mit Angabe: wie ZU-1, die Quelle antwortet unverändert | Stand der Zulassung kommt aus der Datenhaltung |
| ZU-8 Anderer Connector | B, `PRV-CT-181` | Eine Bindung derselben Fachdomäne mit anderem Connector läuft | Sperre gilt für die ganze Fachdomäne |
| ZU-9 Zwischen zwei Zielaufrufen | B, `PRV-CT-181` | `DENIED` nach dem ersten: `STOP`, kein zweiter, `STOPPED`; mit unbekanntem Ausgang des ersten `UNKNOWN` und Schreibsperre | Zulassung gilt auch für den nächsten Aufruf; `beforeWrite` fragt nicht |
| ZU-10 Vor dem bestätigenden Lesen | B, `PRV-CT-181` | `DENIED` nach `APPLIED`: Nach dem Ende `VERIFIED` ohne weiteres Schreiben | Nach der Sperre erneut geschrieben |
| ZU-11 Ende der Sperre | B, `PRV-CT-181` | Wieder `ADMITTED`: alle `VERIFIED` ohne Entscheidung einer Person | Auftrag bleibt bis zu einer Entscheidung liegen |
| ZU-12 Bindung des Vertrags | B, `PRV-CT-182` | Zweite Umsetzung derselben Fachdomäne: `PORT_NOT_CONFIGURED` mit `ConnectorAdmission`. Ohne Umsetzung läuft alles mit einem `TargetConnector`; `DeferredConnector`: ZU-21 | Die zweite ersetzt die erste; ohne Umsetzung gilt nicht zugelassen |

**Späte Erzeugung** (`SPEC-678` Nr. 1 und Nr. 2):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| ZU-13 Kein Code vor der Zulassung | B, `PRV-CT-183` | Initialisierung, Vorlage und Freigabe gelingen ohne `create`; ebenso bei `DENIED` und bei `UNAVAILABLE` ohne frühere Antwort | `create` läuft vor der Zulassung; `descriptor()` läuft vor der Zulassung |
| ZU-14 Genau einmal | B, `PRV-CT-183` | Nach `ADMITTED` ein `create`, auch bei zwei gleichzeitigen Aufträgen, vor der ersten Session | Je Auftrag erzeugt; Session vor `create` |
| ZU-15 Abweichende Beschreibung | B, `PRV-CT-183` | Je eigener Lauf andere Version, Operation und Garantie: kein `read`, `list` und `apply`, keine Session, `DESCRIPTOR_MISMATCH`, `attempts` gleich, ein Logeintrag | Vergleich fehlt; er prüft allein die Version |
| ZU-16 Fehler beim Erzeugen | B, `PRV-CT-183` | `create` wirft einmal mit synthetischem Wert: `CONNECTOR_CREATION_FAILED`, der Wert steht nirgends, die nächste Übernahme läuft | Fehler gilt dauerhaft; Text der Ausnahme im Log |
| ZU-17 Fehler aus `descriptor()` | B, Zusatz nach `SPEC-678` Nr. 1 | Wie ZU-16 | Ausnahme beendet den Worker; sie gilt als Abweichung |
| ZU-18 Falsche Form der Umsetzung | B, `PRV-CT-183` | `TargetConnector` bei umgesetztem Vertrag: `PORT_NOT_CONFIGURED` mit `DeferredConnector` | `TargetConnector` wird trotz Vertrag angenommen |
| ZU-19 Grund der Bibliothek | B, `PRV-CT-183`; die drei übrigen als Zusatz nach `SPEC-678` Nr. 2 | `reasonCodes` nennt je einen der vier Gründe, die allein die Bibliothek setzt: `CONNECTOR_CONFIGURATION_INVALID` | je Grund: angenommen |
| ZU-21 Späte Erzeugung ohne Vertrag | B und I, `PRV-CT-183` | `DeferredConnector` ohne umgesetzten Vertrag, je eigener Lauf für eine Fachdomäne (B) und für `iam` (I): Der Start endet mit `PORT_NOT_CONFIGURED` und `ConnectorAdmission`, kein `create`, kein Auftrag läuft | Ein `DeferredConnector` ohne umgesetzten Vertrag wird angenommen; er wird allein für `iam` angenommen |
| ZU-20 Beigelegte Beschreibung | C, `PTC-CT-06` | Liegt dem Artefakt eine bei, gleicht sie `descriptor()` in allen Angaben | Eine Garantie, eine Operation, ein Grund weicht ab |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Vertrag der Fachdomäne | nicht umgesetzt · einmal · zweimal |
| Antwort | `ADMITTED` · `DENIED` mit L1 · mit L2 · ohne Kennung · `UNAVAILABLE` ohne frühere |
| Zeitpunkt | vor der Session · zwischen zwei Zielaufrufen · nach `APPLIED` · während eines Bestandslaufs · nach einem Restore |
| Auftrag | Entzug · Schutzmaßnahme · Erweiterung |
| Mandant | aktiv · gesperrt · reaktiviert |
| Umsetzung | `TargetConnector` · `DeferredConnector`, noch nicht · mit Erfolg · mit Fehler erzeugt; Beschreibung gleich · abweichend |

**Übergang bis slice-690:** Allein die sichere Seite ist gebaut; der Fall geht mit slice-690.

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Ausfall der Quelle bis slice-690 | B, Übergangsfall ohne Kennung | `UNAVAILABLE` nach `ADMITTED` und eine Ausnahme aus `admit`: kein Aufruf, `ADMISSION_UNAVAILABLE`, auch für einen Entzug. `outageLimit` größer als 0: `INSTALLATION_CONFIGURATION_INVALID` | Bei `UNAVAILABLE` läuft ein Aufruf; Frist angenommen und nicht beachtet |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Ein Reviewer hat ZU-1 bis ZU-21 gegen die Spezifikation gelesen; der Bericht liegt
nach der Vorlage unter `docs/reviews/`.

**Start** (`next` → `in-progress`):
[slice-802](slice-802-warten-wenn-die-fachdomaene-nicht-antwortet.md) liegt in `done/`, und mit ihm
[slice-658](slice-658-erweiterndes-entfernen-und-zurueckhalten-je-zielbindung.md). Kein Slice in `in-progress/` nennt in
§3 `blf-provisioning`, und der Operator hat den Bau freigegeben.

**Bindung nach außen:** in `done/`, bevor
[slice-803](slice-803-verlangte-vertraege-je-fachdomaene-pruefen.md) beginnt; kein Release der Bibliothek vor slice-687.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Sperre und späte Erzeugung gehen nicht in einem Review
  durch. Der erste Teil ist die späte Erzeugung mit ZU-1: Mit umgesetztem Vertrag ist allein ein `DeferredConnector`
  zulässig (ZU-18); die Sperre liefe ohne ihn nicht.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Bis slice-690 wartet die Bibliothek unbegrenzt auf `admit`; eine hängende Quelle hält alle Fachdomänen auf. Ein
  Aufruf geht dabei nicht hinaus, und davor gibt es kein Release. — **Ausgang:** bei der Closure.
- Jeder Aufruf fragt die Quelle; ihre Antwortzeit kommt hinzu und ist nicht gemessen. — **Ausgang:** bei der Closure.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md` §Das Beobachtungs-Register und
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln.

Entsteht bei der Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`,
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)).

**Vorgelagert — offene Beobachtungen sichten:** beim Übergang nach `next/` gegen das
[Register](../observations/README.md).

Alle berührten Sub-Areas GF.
