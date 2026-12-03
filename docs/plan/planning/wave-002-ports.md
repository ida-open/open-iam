# Welle wave-002-ports: Ports, Typen und Signaturstand

**Lifecycle:** Diese Datei entsteht bei der **Eröffnung** der Welle und liegt
flach unter `docs/plan/planning/`; bei Closure wandert sie per `git mv` nach
`done/` (neben ihre `wave-<Kennung>-results.md`). Der Zustand ist die
Verzeichnis-Position — kein Status-Feld. **Geplante Wellen bekommen noch keine
Datei:** Sie stehen in der Roadmap unter *Nächste Wellen* und nirgends sonst —
zwei Positionen, nicht drei.

**Zielmeilenstein:** M2 Port-Stand für parallele Adapter-Sessions (Roadmap, Abschnitt *Meilensteine*).

**Verantwortlich:** Claude Code (Planner). **Datum:** 2026-12-03.

---

## 1. Welle-Ziel

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wann Arbeit eine Welle braucht.

Die Ports, ihre Typen und ihr Signaturstand liegen auf `main`, sodass Adapter-Sessions parallel gegen sie bauen
können; `make contract-test` ist grün gegen Testdoubles. Der Gegenstand stand in der Zeile `wave-002-ports` der
[Roadmap](in-progress/roadmap.md) und ist unten unverändert übernommen.

**Geschnitten sind bei der Eröffnung vier Slices** — die, die in `open/` liegen und der Welle schon zugeordnet sind
(Drift-Log der Roadmap, 2026-12-02). Der übrige Umfang der Zeile (Port- und Typdeklarationen, `blf-catalog`,
Typmodule, `make contract-test`, Signaturstand, Architektur-Fixtures) hat noch keinen Slice; er wird in
`open/` geschnitten und hier in §4 nachgetragen. Die Welle schließt erst, wenn §3 erfüllt ist — vier Slices allein
erreichen M2 nicht.

**Umfang laut Roadmap-Zeile** (bei der Eröffnung aus der Roadmap hierher übernommen; die Zeile selbst liegt nicht
mehr in *Nächste Wellen*): Port- und Typdeklarationen (`blf-api`, `blf-model`, `open-iam-api`, die Ports der IAM-Module
samt `ProvisioningTarget`); Typregistratur und Snapshot (`blf-catalog`); Typmodule; Port-Contract-Fixtures in
`blf-testing` mit `make contract-test`; abgelegter Signaturstand der Ports; die Architektur-Fixtures und -Prüfungen, die
Ports und Typen brauchen, darunter die Bindung der Worker an `BackgroundWorkPort` (`SPEC-279` Nr. 2 d)); darunter
`slice-052`, `slice-055`, `slice-071` und `slice-072`; liest vor dem Bauen (Berichte der Spec-Reviews, Ergebnisnotiz
`wave-009-spec-review`): `slice-016` M-3 (Fixtures zu den Verboten der Architekturprüfung: Kubernetes und JPA im Kern,
Abhängigkeit auf `blf-policy`, Architektur-Ausnahme nach `SPEC-080`)

## 2. Trigger (Welle startet)

- `wave-001-geruest-und-gates` und `wave-010-durchstich` liegen in `done/`.
- Die Spezifikation auf `main` führt zu jedem Driving und Driven Port Operationen und Datentypen (Bedingung der
  Roadmap-Zeile; die Slices prüfen sie je Port gegen ihre `SPEC-*`).
- **Abweichung von der Roadmap-Zeile, auf Auftrag des Operators:** Die Roadmap verlangt, dass die ADRs der Zeile auf
  `Accepted` stehen. Stand bei der Eröffnung: Auf `Proposed` stehen
  [ADR-0002](../adr/0002-code-first-objektmodell.md), [ADR-0005](../adr/0005-opentelemetry-collector.md),
  [ADR-0007](../adr/0007-deploymentunabhaengiges-framework.md),
[ADR-0009](../adr/0009-zentraler-business-logic-catalog.md),
  [ADR-0016](../adr/0016-identity-provider-und-provisioning-connector-integration.md),
  [ADR-0018](../adr/0018-provisionierungsziele-connector-vertrag.md), [ADR-0021](../adr/0021-workflow-engine.md),
  [ADR-0023](../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md),
  [ADR-0026](../adr/0026-lebenszyklus-der-identitaet.md), [ADR-0027](../adr/0027-pseudonymisierung-im-framework.md),
  [ADR-0030](../adr/0030-pkcs1-v15-signaturen-in-zertifikatsketten.md),
  [ADR-0040](../adr/0040-governance-rollen-anfragen-funktionstrennung.md),
  [ADR-0043](../adr/0043-eigene-autorisierung-mit-ausgelieferter-policy.md),
  [ADR-0044](../adr/0044-vertrag-des-policy-ports.md), [ADR-0045](../adr/0045-aenderungen-zu-eigenen-gunsten.md),
  [ADR-0051](../adr/0051-fuehrende-quellen-und-bestandsaufnahme.md),
  [ADR-0054](../adr/0054-zugriffsangebote-auf-einzelne-objekte-und-bestellkatalog.md) und
  [ADR-0059](../adr/0059-sammelanfrage-als-gebuendelte-einzelanfragen.md); auf `Accepted` stehen die übrigen der
  Zeile. Die Welle startet trotzdem: Der Operator hat die Abarbeitung zweimal angewiesen. **Nacharbeit je Slice,
  wenn eine ADR anders angenommen wird;** ein Slice, der mit einer Abweichung schließt, die allein eine
  `Proposed`-ADR deckt, folgt dem Ausgang des Schritts im Command `implement-slice` (Beobachtung
  `abweichung-gedeckt-von-proposed-adr`). Die Zeile im Drift-Log der Roadmap hält die Abweichung fest.

## 3. Closure-Trigger (Welle schließt)

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wann Arbeit eine Welle braucht — der Trigger muss das *Mehr* gegenüber den
einzelnen Slice-DoDs benennen; kann er das nicht, liegt keine Welle vor.

- Alle Slices aus §4 liegen in `done/`, auch die, die nach der Eröffnung hinzukommen.
- Die Meilenstein-Bedingung von M2 gilt: `make contract-test` ist grün gegen Testdoubles, und der Signaturstand der
  Ports liegt auf `main`.
- `make gates` ist grün.
- Der Trigger-Audit der ADRs der Roadmap-Zeile ist gelaufen: Für jede, die bei der Eröffnung `Proposed` war, steht
  der Stand und, wo sie anders angenommen wurde, der Slice mit der Nacharbeit in der Closure-Notiz.
- Closure-Notiz `wave-002-ports-results.md` mit Lerneintrag.

## 4. Slices in dieser Welle

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine — der Zustand eines Slice ist sein
Lifecycle-Verzeichnis und wird hier **nicht** gespiegelt.

Die Kennung ist ein **Link auf die Slice-Datei**; `<lifecycle>` ist das
Verzeichnis, in dem sie gerade liegt (`open`, `next`, `in-progress` oder `done`).
Der Pfad nennt den Ort, keinen Status — er wird beim Übergang des Slice wie jeder
andere Link nachgezogen, und ein Link-Check meldet das fehlende Ziel, wenn es
vergessen wird.

| Slice | Titel | Bezug |
|---|---|---|
| [slice-052](open/slice-052-signaturen-der-persistenz-ports.md) | Signaturen der Persistenz- und Prozess-Ports nach der
Spezifikation (`find` mit `index?`, `list(tx, state?)`) |
[LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
[LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) |
| [slice-055](in-progress/slice-055-audit-ereignis-nach-der-spezifikation.md) | Audit-Ereignis nach der Spezifikation:
`governance`, `transition`, kanonischer Inhalt (`AuditEventDraft`) |
[LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[LH-QA-13](../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) |
| [slice-071](open/slice-071-eventwriter-fuer-die-ereignisse-der-module.md) | `EventWriter` für die Ereignisse der
Module | [LH-FA-04](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) |
| [slice-072](in-progress/slice-072-hintergrundarbeit-der-iam-module.md) | Hintergrundarbeit der IAM-Module über
`IamBackgroundWorkPort` | [LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) |

Offen bei der Eröffnung: Slices für den übrigen Umfang der Roadmap-Zeile (siehe §1) sind noch zu schneiden; sie
werden hier nachgetragen, bevor einer von ihnen startet. Reihenfolge der vier: `slice-052` und `slice-055` ändern
Signaturen in `blf-api` und gehen dem Ablegen des Signaturstands voraus; `slice-055` und `slice-071` sind über den
Inhalt von `RoleAssignmentChanged.v1` verbunden (`slice-071` führt ihn aus, `slice-055` legt ihn fest).

## 5. Abhängigkeiten

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Roadmap-Struktur: fünf Abschnitte.

- Blockiert: `wave-003-persistenz` (Ports und Signaturstand, auf denen der Adapter baut), `wave-004-kern` und
  `wave-006-adapter` (diese hängt allein an `wave-002-ports`, nicht an 003 bis 005).
- Wird blockiert von: nichts außer den Triggern in §2.

## 6. Out-of-Scope für diese Welle

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Eröffnung Schritt 1 — Out-of-Scope gehört zur
Zielsetzung: Was nicht ausdrücklich ausgeschlossen ist, dehnt die Welle, bis
der Closure-Trigger unerreichbar wird.

- Adapter, Speicher und Schemadatei — `wave-003-persistenz` und `wave-006-adapter`; hier allein Deklarationen,
  Signaturen und Testdoubles.
- Die Regelsprache, die Neuberechnung und die Policy mit ihrer Zuteilung — `wave-004-kern`
  (darunter `slice-073`, der `wave-004-kern` zugeordnet ist).
- Die Werte und Typen der Datenhaltung (`slice-059`) und die Schemaressource (`slice-053`) — `wave-003-persistenz`.
- Die Log-Operation von `ObservabilityPort` (`slice-063`) — sie startet erst nach `done/` dieser Welle.
- Die IAM-Module selbst — `wave-005-iam`; hier allein ihre Ports.
- Das Annehmen der `Proposed`-ADRs — eine Entscheidung des Menschen, kein Teil dieser Welle; die Welle baut, ohne sie
  anzunehmen.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-traceability.md`
§Herkunfts-Anker für Steering-Loop-Regeln — dort die **Ruheort-Regel**: Die
beiden Zeiger unten sind so zu schreiben, wie sie vom Ruheort `done/` auflösen,
nicht vom Schreibort.

Ergebnis: entsteht bei der Closure (`wave-002-ports-results.md`, Geschwister im Ruheort `done/`).
Zähler: entsteht bei der Closure (Beobachtungs-Register, eine Ebene über dem Ruheort).

Beobachtungs-Register bei der Eröffnung: Die Ablage führt `BEO-ALL` mit vielen Einträgen. Gesichtet ist nur der
Eintrag, der diese Eröffnung betrifft: `abweichung-gedeckt-von-proposed-adr` (verkörpert, siehe §2). Ob ein weiterer
offener Eintrag mit dieser Welle die Zahl 3 erreicht, hat die Eröffnung nicht Eintrag für Eintrag gezählt; das
leistet die Sichtung je Slice in dessen §8 und die Closure der Welle.
