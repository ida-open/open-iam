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
[Roadmap](../in-progress/roadmap.md) und ist unten unverändert übernommen.

**Geschnitten sind bei der Eröffnung vier Slices** — die, die in `open/` liegen und der Welle schon zugeordnet sind
(Drift-Log der Roadmap, 2026-12-02). Der übrige Umfang der Zeile (Port- und Typdeklarationen, `blf-catalog`,
Typmodule, `make contract-test`, Signaturstand, Architektur-Fixtures) hatte keinen Slice; er ist seither in
`open/` geschnitten (`slice-134` bis `slice-147`) und steht in §4. Die Welle schließt erst, wenn §3 erfüllt ist — die
vier ersten Slices allein erreichen M2 nicht.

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
  [ADR-0002](../../adr/0002-code-first-objektmodell.md), [ADR-0005](../../adr/0005-opentelemetry-collector.md),
  [ADR-0007](../../adr/0007-deploymentunabhaengiges-framework.md),
[ADR-0009](../../adr/0009-zentraler-business-logic-catalog.md),
  [ADR-0016](../../adr/0016-identity-provider-und-provisioning-connector-integration.md),
  [ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md), [ADR-0021](../../adr/0021-workflow-engine.md),
  [ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md),
  [ADR-0026](../../adr/0026-lebenszyklus-der-identitaet.md),
  [ADR-0027](../../adr/0027-pseudonymisierung-im-framework.md),
  [ADR-0030](../../adr/0030-pkcs1-v15-signaturen-in-zertifikatsketten.md),
  [ADR-0040](../../adr/0040-governance-rollen-anfragen-funktionstrennung.md),
  [ADR-0043](../../adr/0043-eigene-autorisierung-mit-ausgelieferter-policy.md),
  [ADR-0044](../../adr/0044-vertrag-des-policy-ports.md), [ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md),
  [ADR-0051](../../adr/0051-fuehrende-quellen-und-bestandsaufnahme.md),
  [ADR-0054](../../adr/0054-zugriffsangebote-auf-einzelne-objekte-und-bestellkatalog.md) und
  [ADR-0059](../../adr/0059-sammelanfrage-als-gebuendelte-einzelanfragen.md); auf `Accepted` stehen die übrigen der
  Zeile. Die Welle startet trotzdem: Der Operator hat die Abarbeitung zweimal angewiesen. **Nacharbeit je Slice,
  wenn eine ADR anders angenommen wird;** ein Slice, der mit einer Abweichung schließt, die allein eine
  `Proposed`-ADR deckt, folgt dem Ausgang des Schritts im Command `implement-slice` (Beobachtung
  `abweichung-gedeckt-von-proposed-adr`). Die Zeile im Drift-Log der Roadmap hält die Abweichung fest.
  Dazu kommt [ADR-0073](../../adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md), nicht eine der ADRs der
  Roadmap-Zeile. Bei der Eröffnung stand sie auf `Proposed`. Der Operator nahm sie am 2026-12-08 in dieser Fassung
  an. Ihre Entscheidung über den wachsenden Beispielsatz deckt die Beispiele B20 bis B28 von `slice-146`.

## 3. Closure-Trigger (Welle schließt)

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wann Arbeit eine Welle braucht — der Trigger muss das *Mehr* gegenüber den
einzelnen Slice-DoDs benennen; kann er das nicht, liegt keine Welle vor.

- Alle Slices aus §4 liegen in `done/`, auch die, die nach der Eröffnung hinzukommen.
- Die Meilenstein-Bedingung von M2 gilt: `make contract-test` ist grün gegen Testdoubles, und der Signaturstand der
  Ports liegt auf `main`.
- `make gates` ist grün.
- Der Trigger-Audit der ADRs der Roadmap-Zeile ist gelaufen: Für jede, die bei der Eröffnung `Proposed` war, steht
  der Stand und, wo sie anders angenommen wurde, der Slice mit der Nacharbeit in der Closure-Notiz; dasselbe gilt für
  [ADR-0073](../../adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md).
- Der Carveout-Audit
  [`slice-245`](slice-245-carveout-audit-wave-002-ports.md)
  ist nach M2 abgeschlossen. Sein Audit-Block steht vor der Wellen-Ablage in `done/wave-002-ports-results.md`.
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
| [slice-052](slice-052-signaturen-der-persistenz-ports.md) | Signaturen der Persistenz- und Prozess-Ports nach der Spezifikation (`find` mit `index?`, `list(tx, state?)`) | [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) |
| [slice-055](slice-055-audit-ereignis-nach-der-spezifikation.md) | Audit-Ereignis nach der Spezifikation: `governance`, `transition`, kanonischer Inhalt (`AuditEventDraft`) | [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit), [LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) |
| [slice-071](slice-071-eventwriter-fuer-die-ereignisse-der-module.md) | `EventWriter` für die Ereignisse der Module | [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) |
| [slice-072](slice-072-hintergrundarbeit-der-iam-module.md) | Hintergrundarbeit der IAM-Module über `IamBackgroundWorkPort` | [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) |
| [slice-134](slice-134-contract-test-geruest-und-faelle-der-vorhandenen-ports.md) | `make contract-test`: Gerüst im Testkit und Fälle der vorhandenen Driven Ports | [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität), [LH-QA-20](../../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität) |
| [slice-135](slice-135-persistenz-ports-zaehler-audit-kette-und-commands.md) | Persistenz-Ports, Teilstück: `CounterStore`, `AuditChainStore`, `CommandStore`, `TenantRegistry.update` | [LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen), [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) |
| [slice-136](slice-136-audit-und-aussteller-ports.md) | Ports des Audits und der Aussteller: Lesen, Prüfen, Aufbewahren, Schlüsselbestand | [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit), [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) |
| [slice-137](slice-137-policy-ports-und-systemrollen.md) | Ports der Policy: `PolicyQueryPort`, `PolicyDataSource`, `SystemRoleProvider`, `CursorKeyProvider` | [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit), [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) |
| [slice-138](slice-138-pseudonymisierung-und-ablage-ports.md) | Ports der Pseudonymisierung und der Ablage außerhalb der Datenhaltung | [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute), [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) |
| [slice-139](slice-139-prozess-messaging-und-observability-ports.md) | Ports von Prozess, Messaging und Observability | [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse), [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) |
| [slice-140](slice-140-einstiegs-ports-des-kerns.md) | Einstiegs-Ports des Kerns: `BusinessLogicRuntime`, `FrameworkLifecycle`, Katalog, Neuberechnung | [LH-FA-09](../../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework), [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) |
| [slice-141](slice-141-iam-ports-fuer-ziele-und-quellen.md) | IAM-Ports für Ziele und Quellen, gebaut: `TargetReferences`, `TargetReferencePort`, `FieldKey`, `FieldFlowDirectory`, vier `ErrorCode`; `IdentitySource` und vier `SOURCE_*`-Codes liegen in `slice-142`, `TGT-CT`/`REF-CT`/`SRC-CT` in `slice-152`, die Angleichung von `ProvisioningTarget` in den Zeilen `wave-005-iam`, `wave-006-adapter` der Roadmap | [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung), [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) |
| [slice-142](slice-142-iam-use-case-ports-identitaet-mandant-und-zuordnung.md) | IAM-Use-Case-Ports von Identität, Mandant, Zuordnung und Quellen | [LH-FA-37](../../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung), [LH-FA-26](../../../../spec/lastenheft.md#lh-fa-26--iam-iga-funktionen-als-einbettbare-libraries) |
| [slice-143](slice-143-iam-use-case-ports-zugriff-governance-und-provisionierung.md) | IAM-Use-Case-Ports von Zugriff, Governance und Provisionierung | [LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog), [LH-FA-39](../../../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) |
| [slice-144](slice-144-typdeklaration-annotationen-und-iam-typartefakte.md) | Typdeklaration: Annotationen und `TypeModuleProvider` in `blf-api`, die drei IAM-Typartefakte | [LH-FA-01](../../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code), [LH-FA-34](../../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen) |
| [slice-145](slice-145-typregistratur-snapshot-und-vergleich.md) | Typregistratur, Snapshot-Ableitung und Vergleich in `blf-catalog`, `SchemaQueryPort` | [LH-FA-01](../../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code), [LH-FA-07](../../../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-kompatibilitätsvergleich) |
| [slice-146](slice-146-architektur-fixtures-fuer-ports-und-typen.md) | Architektur-Fixtures und -Prüfungen für Ports und Typen: Worker-Bindung, Portliste, `slice-016` M-3 | [LH-QA-04](../../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung), [LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung) |
| [slice-147](slice-147-signaturstand-und-vollstaendigkeit-des-pruefaufbaus.md) | Signaturstand der Ports ablegen, `make contract-test` gegen die geschlossene Liste vervollständigen | [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität), [LH-QA-20](../../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität) |
| [slice-148](slice-148-testkit-modul-der-iam-ports.md) | Testkit-Modul `open-iam-testing` für die Ports von `open-iam-api`, `make contract-test` über beide Testkit-Module | [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität), [LH-QA-04](../../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung), [LH-QA-15](../../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene) |
| [slice-149](slice-149-objekt-und-relationsspeicher-rest-der-signaturen-und-faelle.md) | Objekt- und Relationsspeicher: Rest der Signaturen, Löschprotokoll, Fälle `ISO-04`, `-05`, `-06` | [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) |
| [slice-150](slice-150-outbox-und-neuberechnungsspeicher-rest-der-signaturen-und-faelle.md) | Outbox- und Neuberechnungsspeicher: Rest der Signaturen, Fälle `PERS-CT-05`, `-12`, `-13` | [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse), [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) |
| [slice-151](slice-151-recordstore-und-mandantensatz-rest-der-signaturen-und-faelle.md) | `RecordStore` und Mandantensatz: Rest der Signaturen, Fälle `PERS-CT-09`, `-10`, `-14` | [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung), [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) |
| [slice-152](slice-152-iam-vertragsfaelle-tgt-ref-src-ct-und-doubles.md) | IAM-Vertragsfälle `TGT-CT`, `REF-CT`, `SRC-CT` und ihre Doubles in `open-iam-testing` | [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität), [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) |
| [slice-162](slice-162-policy-abfragen-modell-pruefen-simulieren-grenzen-und-pfade.md) | `PolicyQueryPort`: `checkModel`, `simulate`, `limits`, `path[]` | [LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen), [LH-FA-12](../../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik) |
| [slice-163](slice-163-isolationsfaelle-der-policy-ports-und-verletzung-bei-ausfall.md) | Isolationsfälle `ISO-*` der Policy-Ports, `endsUnavailable` enger | [LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation), [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) |
| [slice-165](slice-165-signaturen-von-tresor-und-schluesselsatz-der-pseudonymisierung.md) | Signaturen von Tresor und Schlüsselsatz der Pseudonymisierung nach der Spezifikation | [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute), [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) |
| [slice-166](slice-166-kennungen-und-abweisungen-von-rueckfuehrung-laeufen-und-ablage.md) | Kennungen und Abweisungen von Rückführung, Läufen und Ablage nach der Spezifikation | [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute), [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) |
| [slice-167](slice-167-faelle-der-fehlercodes-und-der-command-id-der-pseudonymisierung.md) | Fälle zu drei Fehlercodes und zur commandId an den Driving Ports der Pseudonymisierung | [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute), [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) |
| [slice-169](slice-169-luecken-von-tresor-und-schluesselsatz-architect-entscheid-danach-faelle.md) | Lücken von Tresor und Schlüsselsatz: Architect-Entscheid, danach Fälle | [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute), [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) |
| [slice-170](slice-170-objekt-ports-operationen-und-typen-nach-der-spezifikation.md) | Objekt-Ports: fehlende Operationen und Typen nach der Spezifikation | [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) |
| [slice-171](slice-171-szenarien-der-driving-ports-ohne-traeger.md) | Szenarien der Driving Ports ohne Träger und `OWN-ADAPTER-02` | [LH-FA-09](../../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework), [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) |
| [slice-172](slice-172-initialization-participant-typ-und-faelle.md) | `InitializationParticipant`: Typ und Fälle nach der Festlegung durch den Architect | [LH-FA-09](../../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework) |
| [slice-173](slice-173-luecken-der-einstiegs-ports-architect-entscheid-danach-faelle.md) | Lücken der Einstiegs-Ports: Architect-Entscheid, danach Fälle | [LH-FA-09](../../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework), [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) |
| [slice-176](slice-176-luecken-von-rueckfuehrung-und-ablage-architect-entscheid-danach-faelle.md) | Lücken von Rückführung und Ablage: Architect-Entscheid, danach Fälle | [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute), [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) |
| [slice-177](slice-177-szenarien-der-policy-abfragen-ohne-fall-und-vollstaendigkeit-der-rechterelevanz.md) | Szenarien von `check`, `explain`, `objects`, `identities` und Vollständigkeit von `rightsRelevant` | [LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen), [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) |
| [slice-178](slice-178-szenarien-der-use-case-ports-von-zugriff-governance-und-provisionierung.md) | Szenarien der Use-Case-Ports von Zugriff und Rollen (vier von dreizehn; Governance `slice-194`, Provisionierung und Bestandsaufnahme `slice-195`) in `open-iam-testing` | [LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog), [LH-FA-39](../../../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung), [LH-FA-40](../../../../spec/lastenheft.md#lh-fa-40--funktionstrennung-sod), [LH-FA-42](../../../../spec/lastenheft.md#lh-fa-42--rezertifizierung), [LH-FA-46](../../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten), [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) |
| [slice-179](slice-179-hintergrundarbeit-der-sammelereignisse-der-abweisungen-in-blf-api-und-testkit.md) | `BackgroundWork.ISSUER_REJECTION_SUMMARY` in `blf-api` samt Signaturstand und Szenarien im Testkit | [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung), [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) |
| [slice-180](slice-180-luecken-der-objekt-ports-architect-entscheid-danach-faelle.md) | Lücken der Objekt-Ports: Architect-Entscheid, danach Fälle | [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) |
| [slice-182](slice-182-luecken-der-policy-abfragen-architect-entscheid-danach-faelle.md) | Lücken der Policy-Abfragen: Architect-Entscheid, danach Fälle | [LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen), [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) |
| [slice-183](slice-183-luecken-der-iam-vertragsfaelle-architect-entscheid-danach-faelle.md) | Lücken der IAM-Vertragsfälle: Architect-Entscheid, danach Fälle | [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität), [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung), [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung), [LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen), [LH-QA-20](../../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität) |
| [slice-185](slice-185-szenarien-der-driving-ports-des-audits-und-der-aussteller.md) | Szenarien der fünf Driving Ports des Audits und der Aussteller | [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit), [LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) |
| [slice-186](slice-186-felder-des-audit-ereignisses-nach-der-spezifikation.md) | Geltungsraum und Lebenszyklus-, Policy- und Mandantenfelder des Audits | [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit), [LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) |
| [slice-236](slice-236-feldgruppen-des-kernaudits-typisieren.md) | Feldgruppen des Kernaudits typisieren | [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit), [LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) |
| [slice-237](slice-237-audit-felder-fuer-identitaeten-datenschutz-und-rechte-typisieren.md) | Audit-Felder für Identitäten, Datenschutz und Rechte typisieren | [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit), [LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) |
| [slice-238](slice-238-audit-felder-fuer-quellen-und-zielsysteme-typisieren.md) | Audit-Felder für Quellen und Zielsysteme typisieren | [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit), [LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) |
| [slice-187](slice-187-luecken-der-audit-ports-architect-entscheid-danach-faelle.md) | Lücken der Schlüssel- und Prüfports sowie fachliche Audit-Feldformen | [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung), [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit), [LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) |
| [slice-191](slice-191-isolationsfaelle-der-vertraege-mit-daten-nach-der-spezifikation.md) | Isolationsfälle `ISO-*` der sechs Verträge mit Daten nach der Spezifikation | [LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation), [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung), [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) |
| [slice-192](slice-192-srp-ct-03-und-ckp-ct-03-fassen-allein-exception.md) | `SRP-CT-03` und `CKP-CT-03` fassen allein `Exception`, kein `Error` | [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität), [LH-QA-20](../../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität) |
| [slice-193](slice-193-luecken-der-policy-ports-architect-entscheid-danach-faelle.md) | Lücken der Policy-Ports: Architect-Entscheid, danach Fälle | [LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation), [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) |
| [slice-194](slice-194-szenarien-der-governance-ports-anfrage-vertretung-ausnahme-rezertifizierung-bericht.md) | Szenarien der fünf Ports der Governance in `open-iam-testing` | [LH-FA-39](../../../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung), [LH-FA-40](../../../../spec/lastenheft.md#lh-fa-40--funktionstrennung-sod), [LH-FA-42](../../../../spec/lastenheft.md#lh-fa-42--rezertifizierung), [LH-FA-43](../../../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte), [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) |
| [slice-195](slice-195-szenarien-der-ports-von-provisionierung-und-bestandsaufnahme.md) | Szenarien von `TargetMappingPort`, `TargetAdoptionPort` und `ProvisioningOrderPort` (`read`, `list`, `decide`) | [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung), [LH-FA-46](../../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten), [LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen), [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) |
| [slice-196](slice-196-errorcodes-der-mandantenmehrdeutigkeit-und-der-gleichheitsauswahl-in-blf-api.md) | Fehlercodes der Mandantenmehrdeutigkeit und der Gleichheitsauswahl in `blf-api` | [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität), [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung), [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) |
| [slice-197](slice-197-luecken-der-rollen-zuweisungs-angebots-und-grant-ports-architect-entscheid-danach-faelle.md) | Lücken der Rollen-, Zuweisungs-, Angebots- und Grant-Ports: Architect-Entscheid, danach Fälle | [LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog), [LH-FA-52](../../../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte), [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) |
| [slice-198](slice-198-luecken-der-einstiegs-ports-aus-slice-171-architect-entscheid-danach-faelle.md) | Allowlist und Betreiberbindung | [LH-FA-09](../../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework), [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) |
| [slice-199](slice-199-szenarien-von-accessrequestport-und-recertificationport-mit-fixture-fuer-stufen-kampagne-und-zeit.md) | Szenarien von `AccessRequestPort` und `RecertificationPort` in `open-iam-testing`, mit Fixture für Stufen, Kampagne und Zeit | [LH-FA-39](../../../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung), [LH-FA-42](../../../../spec/lastenheft.md#lh-fa-42--rezertifizierung), [LH-FA-40](../../../../spec/lastenheft.md#lh-fa-40--funktionstrennung-sod), [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit), [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) |
| [slice-200](slice-200-luecken-der-governance-ports-vertretung-ausnahme-bericht-architect-entscheid-danach-faelle.md) | Lücken der Governance-Ports (Vertretung, Ausnahme, Bericht): Architect-Entscheid, danach Fälle | [LH-FA-39](../../../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung), [LH-FA-40](../../../../spec/lastenheft.md#lh-fa-40--funktionstrennung-sod), [LH-FA-43](../../../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte), [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit), [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) |
| [slice-201](slice-201-zeitsteuerung-lebenszyklus-audit-und-ereignisse-der-governance-ports-szenarien.md) | Szenarien zu Zeitsteuerung, Lebenszyklus, Audit und Ereignissen von `DeputyPort`, `SodExceptionPort` und `AccessReportPort` in `open-iam-testing` | [LH-FA-39](../../../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung), [LH-FA-40](../../../../spec/lastenheft.md#lh-fa-40--funktionstrennung-sod), [LH-FA-41](../../../../spec/lastenheft.md#lh-fa-41--befristete-zuweisungen), [LH-FA-43](../../../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte), [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit), [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) |
| [slice-215](slice-215-weitere-throwable-hinnahmen-der-vertraege-bei-ausfall-je-stelle-entscheiden.md) | Weitere `Throwable`-Hinnahmen der Verträge bei Ausfall: je Stelle entscheiden | [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität), [LH-QA-20](../../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität) |
| [slice-235](slice-235-lesesicht-fuer-iam-rollen-neuberechnungsauftraege-festlegen.md) | Lesesicht des IAM-Testkits für ausstehende Rollen-Neuberechnungsaufträge festlegen | [LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog), [LH-FA-52](../../../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte), [LH-FA-41](../../../../spec/lastenheft.md#lh-fa-41--befristete-zuweisungen), [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung), [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) |
| [slice-202](slice-202-reste-der-ports-von-zugriff-und-rollen-zustand-lesen-zeitsteuerung-mandanten-szenario-und-grant-berechtigung.md) | Reste der Ports von Zugriff und Rollen: Zustand lesen, Zeitsteuerung, Mandanten-Szenario, Grant-Berechtigung | [LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog), [LH-FA-52](../../../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte), [LH-FA-41](../../../../spec/lastenheft.md#lh-fa-41--befristete-zuweisungen), [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung), [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) |
| [slice-203](slice-203-stempel-fuer-make-contract-test-die-laeufe-von-blf-testing-und-open-iam-testing-nicht-bei-jedem-make-gates-wiederholen.md) | Stempel für `make contract-test`: die Läufe von `blf-testing` und `open-iam-testing` nicht bei jedem `make gates` wiederholen | [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität), [LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung) |
| [slice-204](slice-204-szenarien-von-resumetarget-und-der-freigabe-zum-loeschen-von-provisioningorderport.md) | Szenarien der Operationen `resumeTarget`, `releasableTargets` und `confirmAccountRelease` von `ProvisioningOrderPort` (`InventoryPort`: `slice-220`) | [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung), [LH-FA-46](../../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten), [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) |
| [slice-205](slice-205-luecken-der-ports-von-provisionierung-und-zielkonfiguration-architect-entscheid-danach-faelle.md) | Lücken der Ports von Provisionierung und Zielkonfiguration (Abbildung, Erstübernahme, Aufträge): Architect-Entscheid, danach Fälle | [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung), [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) |
| [slice-220](slice-220-szenarien-des-inventoryport-mit-aufbau-fuer-konten-und-bestandsaufnahme-laeufe.md) | Szenarien des `InventoryPort` mit Aufbau für Konten und Bestandsaufnahme-Läufe | [LH-FA-46](../../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten), [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung), [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) |
| [slice-216](slice-216-luecken-von-rueckfuehrung-und-laeufen-architect-entscheid-danach-faelle.md) | Form und Aufbewahrungsrand der `commandId` bei Rückführung und Läufen | [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute), [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) |
| [slice-239](slice-239-identitaetskontext-der-rueckfuehrung-pruefen.md) | Identitätskontext der Rückführung prüfen | [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute), [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) |
| [slice-240](slice-240-freigabe-und-ausfuehrung-der-rueckfuehrung-pruefen.md) | Freigabe und Ausführung der Rückführung prüfen | [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute), [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) |
| [slice-241](slice-241-verworfene-neuberechnungsauftraege-in-der-liste-pruefen.md) | `DISCARDED` in der Port-Liste der Neuberechnungsaufträge (G-8) | [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) |
| [slice-242](slice-242-unbekannte-cursor-am-auditchainstore-abweisen.md) | Neutraler unbekannter Cursor im Audit-Kettenspeicher | [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit), [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) |
| [slice-243](slice-243-vertragsraender-von-laufzeit-und-unbestimmten-werten.md) | Vertragsränder von Laufzeit und unbestimmten Werten | [LH-FA-09](../../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework), [LH-FA-12](../../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik), [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) |
| [slice-217](slice-217-person-je-zuordnung-in-der-fixture-der-rueckfuehrung-dieselbe-person-und-identity-context-mismatch.md) | Person je Zuordnung in der Fixture der Rückführung: dieselbe Person und `IDENTITY_CONTEXT_MISMATCH` | [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute), [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) |
| [slice-218](slice-218-pseudonymization-unavailable-ohne-rueckfuehrung-am-objectcommandport.md) | `PSEUDONYMIZATION_UNAVAILABLE` ohne Rückführung: Fälle von `PSEUDO-E2E-011` am `ObjectCommandPort` | [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute), [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) |
| [slice-219](slice-219-wiederholung-einer-command-id-bei-gesperrtem-mandanten-geloeschtem-objekt-und-aufbewahrung-am-laufport.md) | Wiederholung einer `commandId` bei gesperrtem Mandanten, gelöschtem Objekt und Aufbewahrung am Laufport | [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute), [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) |
| [slice-225](slice-225-weitere-ursachen-von-pseudonymization-unavailable-am-objectcommandport.md) | Weitere Ursachen von `PSEUDONYMIZATION_UNAVAILABLE` am `ObjectCommandPort`: Ausfall von Provider und Tresor, Siegelzeile, zurückgerollte Siegelung, doppelter Suchschlüssel, Wiederholung mit vernichtetem Schlüssel | [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute), [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) |
| [slice-226](slice-226-vertraege-der-rechtepruefung-modellpruefung-und-zugriffsdaten-festlegen.md) | Öffentliche Modulverträge der Rechteprüfung, Modellprüfung und Zugriffsdaten mit Isolationsfällen festlegen | [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität), [LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) |
| [slice-227](slice-227-stempel-nach-fehlgeschlagenem-gradle-lauf-erhalten.md) | Gültige Altbelege nach fehlerhaftem Testlauf erhalten | [LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung) |
| [slice-228](slice-228-teststempel-nach-wirksamen-eingaben-bilden.md) | Modelltests in ein internes Gradle-Projekt verlagern und Stempelübernahme belegen | [LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung) |
| [slice-245](slice-245-carveout-audit-wave-002-ports.md) | Carveout-Audit nach M2 vor der Wellen-Ablage | [LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung) |

`slice-135` schließt als Teilstück; sein Rest (`ObjectStore` und `RelationStore`, `OutboxStore` und
`RecalculationStore`, `RecordStore` und
Mandantensatz) liegt in `slice-149` bis `slice-151`. Die Slices `slice-134` bis `slice-147` schneiden den übrigen Umfang
der Roadmap-Zeile (siehe §1) nach Familie: ein
Gerüst von `make contract-test` (`slice-134`), je Familie von Ports Deklaration, Testdoubles und Fälle (`slice-135` bis
`slice-143`), Typdeklaration und Typregistratur mit Snapshot (`slice-144`, `slice-145`), die Architektur-Fixtures
(`slice-146`) und der Signaturstand mit der Vollständigkeit des Prüfaufbaus (`slice-147`). Die Vertragsfälle `TGT-CT`,
`REF-CT`, `SRC-CT` mit ihren Doubles trägt `slice-152`.

Aus der Closure von `slice-137` kommen `slice-162` (Operationen und Felder von `PolicyQueryPort`, die die
Spezifikation offen lässt) und `slice-163` (`ISO-*` der Policy-Ports) hinzu. Ihre übrigen Reste liegen außerhalb der
Welle: `slice-160` (Autorisierungsschritt) in `wave-003-persistenz`, `slice-161` (`POL-CT-06`) in `wave-005-iam`.

Aus der Closure von `slice-163` kommen `slice-191` (Isolationsfälle der sechs Verträge mit Daten nach `SPEC-388`
Nr. 1), `slice-192` (Hinnahme von `Exception` statt `Throwable` in `SRP-CT-03` und `CKP-CT-03`) und `slice-193` (die
drei Lücken der Policy-Ports: `current` ohne Schlüssel, Linie zwischen Sicht und Port bei Ausfall, `code` und `model`
bei `DENY`, und die Fälle danach) hinzu; `POL-CT-20` und die Zeitüberschreitung `POLICY_MAX_DURATION` trägt
`slice-160` (`wave-003-persistenz`). `slice-193` und `slice-182` (Lücken der Policy-Abfragen) tragen verschiedene
Fragen und gleichen sich beim Start gegeneinander ab.

Aus der Closure von `slice-165` kommt `slice-169` (die vier Lücken, die `slice-165` benennt, und die Fälle danach)
hinzu; `slice-166` und `slice-167` tragen sie nicht.

Aus der Closure von `slice-166` kommt `slice-176` (die zwei Lücken, die `slice-166` benennt: Sortierfolge des Textes und
Übergang nach `EXPIRED`, und die Fälle danach) hinzu; `slice-167`, `slice-168`, `slice-169` und `slice-173` tragen sie
nicht.

Aus der Closure von `slice-136` kommen `slice-185` (Szenarien der fünf Driving Ports `AuditQueryPort`, `AuditVerifier`,
`AuditRetention`, `IssuerRejectionPort` und `IssuerKeyRecordPort`), `slice-186` (Felder von `AuditEvent` nach
`SPEC-123`) und `slice-187` (Lücken der Audit-Ports: Architect-Entscheid, danach Fälle) hinzu; `slice-171`, `slice-173`
und `slice-152` tragen sie nicht.

Aus dem Review von `slice-162` kommt `slice-177` (Szenarien der vier Operationen von `PolicyQueryPort`, die `slice-162`
nicht führt, und die Vollständigkeit von `rightsRelevant`); die Lücken der Spezifikation, die das Review nennt, hat der
Architect in `SPEC-387` Nr. 9 und Nr. 10 geschlossen.

Aus der Verifikation von `slice-177` (F-5) kommt `slice-182` (die zehn Lücken der Spezifikation, die der Lauf antraf,
und der aktive Stand je Geltungsraum von `PolicyQueryPort`, den `slice-163` nicht trägt; Lücke 10 ist als gelesen zu
bestätigen) hinzu.

Aus der Verifikation von `slice-152` (V-3) kommt `slice-183` (die Lücken der Spezifikation zu `REF-CT`, `SRC-CT`,
`ISO-09` und `TGT-CT`, die Form des Aufbaus für Driving Adapter und die Sichtbarkeit von `runCases`, `oracle` und
`ContractCase`, die `slice-152` als „Architect-Frage, Träger offen“ führt) hinzu.

Aus der Closure von `slice-170` kommen `slice-180` (die Lücken G-1 bis G-9, die `slice-170` und seine Verifikation
benennen, darunter `OBJECT_REFERENCED` bei ausgehender Relation und `RELATION_INVALID` bei fehlender Quelle, und die
Fälle danach) hinzu; `slice-181` (Umsetzung von `delete`, `list` und den Relationen in `ObjectComponent`) und
`slice-190` (Anwendungsfälle des führenden Moduls über `ObjectWriter` mit der Version des Snapshots) liegen außerhalb
der Welle in `wave-004-kern` und `wave-005-iam`, weil sie Umsetzungen brauchen, die diese Welle nicht baut.

Aus dem Verifikationsbericht von `slice-143` (V-1) kommt `slice-178` (Szenarien der dreizehn Use-Case-Ports von Zugriff,
Governance und Provisionierung in `open-iam-testing`; `slice-152` trägt sie nicht).

Aus dem Plan von `slice-178` (Liefer-Punkte 2 und 3, dort „Benannt statt gebaut“) kommen `slice-194` (Szenarien der
fünf Ports der Governance) und `slice-195` (Szenarien der drei Ports `TargetMappingPort`, `TargetAdoptionPort` und
`ProvisioningOrderPort` mit `read`, `list` und `decide`) hinzu; die zwölf Architect-Fragen aus `slice-178` §3 tragen
sie nicht, sie gehen nach der Verifikation von `slice-178` als Architect-Slice an den Planner.

Aus der Verifikation von `slice-171` (V-1, V-6) kommen `slice-196` (die drei Einträge `TENANT_CONTEXT_AMBIGUOUS`,
`QUERY_ATTRIBUTE_NOT_INDEXED` und `PSEUDONYM_QUERY_UNSUPPORTED` in `ErrorCode`, `G-171-7`, die die Spezifikation schon
entscheidet) und `slice-198` (die Lücken der Einstiegs-Ports `G-171-1` bis `G-171-6` und `G-171-8`, die `slice-173`
nicht führt; Architect-Entscheid, danach Fälle) hinzu. Aus der Verifikation von `slice-178` (V-4, Fragen 5 bis 15)
kommt `slice-197` (die Lücken der vier Ports von Zugriff und Rollen nach der Bereinigung der Fragen 5, 13 und 15 und
die Liste „In Punkt 1“ aus „Benannt statt gebaut“); `slice-194` und `slice-195` tragen sie nicht.

Aus dem Plan von `slice-194` (§1 und §3, „Benannt statt gebaut“) kommen `slice-199` (die Szenarien von
`AccessRequestPort` und `RecertificationPort` mit der Fixture für Stufen, Kampagne und Zeit, die `slice-194` nicht
herstellt) und `slice-200` (die elf Architect-Fragen aus §3 von `slice-194` zu Vertretung, Ausnahme und Bericht und die
doppelte Überschrift `### SPEC-367` aus der Verifikation von `slice-197`; Architect-Entscheid, danach Fälle) hinzu;
`slice-194` trägt beide nicht. Ebenfalls aus dem Plan von `slice-194` (§3, „Benannt statt gebaut“, Punkt „Zu den
gebauten Ports“) kommt `slice-201` (Szenarien zu Zeitsteuerung `EXPIRED`, Lebenszyklus und Wechsel der Vorgesetzten,
Audit und Ereignissen, Meldung nach Ablauf einer Ausnahme und den Berichtsfeldern von `DeputyPort`, `SodExceptionPort`
und `AccessReportPort`, die `slice-194` nicht fährt); die Antworten zu `slice-200` ändern Szenarien, die er trägt.
Aus dem Review von `slice-196` (F-2) trägt `slice-243` die Prüfreihenfolge der Adressverwendung `OTHER`
und den Nachweis von `NOT_INITIALIZED` vor der Mandantenprüfung am Driving Port der Laufzeit. `slice-198` trägt
die Übernahme von Freigabeschlüsseln und Betreiberbindungen. Beide Slices gehen `slice-147` voraus.

Aus §3 von `slice-197` („Träger der Reste von Lücke 1“) kommt `slice-202` (Neuberechnungsauftrag, Audit und Ereignisse
der vier Ports von Zugriff und Rollen, Zeitsteuerung von Zuweisung und Zugriff, Mandanten-Szenario von `access-grant`
und Bindung der Berechtigung von `GRT-SC-03`; was `ACCESS_NOT_GRANTED` braucht, trägt `wave-005-iam`) hinzu;
`slice-183` entscheidet allein die Form des Aufbaus (Lücke 5, gemeinsam mit Lücke 1 von `slice-197`) und baut die
Reste nicht.

`slice-203` (Stempel für `make contract-test`) ist dringend, Operator-Anforderung vom 2026-12-04: `make gates` dauert
etwa 5,5 bis 6 Minuten, weil das Gate `contract-test` die Tests von `blf-testing` und `open-iam-testing` ohne Stempel
bei jedem Lauf fährt, nur um den Bericht zu schreiben. Der Architect entscheidet im Slice, ob `SPEC-513` und
`SPEC-081` genügen oder [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) eine Folge-ADR schärft.

Aus dem Plan von `slice-195` (§3, „Benannt statt gebaut“) kommt `slice-204` (Szenarien von `InventoryPort` und von
`resumeTarget`, `releasableTargets` und `confirmAccountRelease` des `ProvisioningOrderPort`; was `slice-195` nicht
fährt). Aus der Verifikation von `slice-195` (V-2, V-3, V-4) kommt `slice-205` (die Architect-Fragen aus §3 von
`slice-195` zu Abbildung, Erstübernahme und Aufträgen, die Lesart zu `SPEC-348` Nr. 13 bei `decide`, danach Fälle):
Die Fragen standen allein als „Architect-Frage, Träger offen“, und `slice-204` schließt sie ausdrücklich aus.
Aus dem Plan von `slice-204` (§3, „Architect-Fragen“, dort Nr. 10 bis 19) kommen zehn weitere Fragen zu `resumeTarget`,
`releasableTargets` und `confirmAccountRelease` in `slice-205` (dort Nr. 11 bis 20; Berechtigung je `sourceTypeId`,
Ordnung von `items`, Berechtigung und Lesbarkeit je Auftrag, Bedingung bei leerer Menge, `version` bei Wiederaufnahme,
Ziele mit bestehender Freigabe, doppelte `targetIds`, Textordnung von `targetId`, Zustände der Identität, eingeschränkte
Berechtigung), dazu die Codes `ACCOUNT_RELEASE_INVALID` und `PROVISIONING_RESUME_REJECTED`, die `ErrorCode` nicht
führt, als Träger der Teil-Vermerke. Aus dem Plan von `slice-204` (§3, „Benannt statt gebaut“; Rückführung nach dessen
§4) kommt `slice-220` (Szenarien des `InventoryPort` mit Aufbau für Konten und Bestandsaufnahme-Läufe).

Aus dem Review und der Verifikation von `slice-167` (F-1: Träger der benannten Reste fehlten im Repo) kommen
`slice-216` (die vier Lücken `G-167-1` bis `G-167-4`: Stelle der Form der `commandId`, Gleichheit am Ablauf der
Aufbewahrung, Selbst-`REJECT`, Ausfall gegenüber dem Zustand bei `execute`; Architect-Entscheid, danach Fälle),
`slice-217` (Person je Zuordnung in der Fixture, `SPEC-348` Nr. 5 und `IDENTITY_CONTEXT_MISMATCH`), `slice-218`
(`PSEUDONYMIZATION_UNAVAILABLE` ohne Rückführung am `ObjectCommandPort`) und `slice-219` (Wiederholung bei gesperrtem
Mandanten, gelöschtem Objekt und die Aufbewahrung am Laufport) hinzu; `slice-176`, `slice-168` und `slice-169` tragen
sie nicht.

Aus Plan, Review und Verifikation von `slice-218` (F-3, V-1, V-3) kommt `slice-225` (die Ursachen von
`PSEUDONYMIZATION_UNAVAILABLE` am `ObjectCommandPort`, die `slice-218` benennt statt baut: Ausfall von Provider und
Tresor, Siegelzeile, zurückgerollte Siegelung, zweimal doppelter Suchschlüssel, Wiederholung mit vernichtetem
`MAC`-Schlüssel); die vier Lücken `G-218-1` bis `G-218-4` trägt `slice-169`.

Aus dem Review und der Verifikation von `slice-192` (F-3, V-4) kommt `slice-215` (die weiteren Hinnahmen von
`Throwable` bei Ausfall: `expectFailure` in `ContractExpect.kt`, `SecretProviderContract.refuses`,
`ProcessExecutionContract.refuses`; je Stelle entscheiden, nach der Antwort des Architect zu `slice-193` G-163-2).

Aus dem Review von `slice-175` (F-5) kommt `slice-179` (die Art `ISSUER_REJECTION_SUMMARY` in `BackgroundWork` und ihre
Szenarien im Testkit); Zähler, Sammelereignis und Metrik in `blf-security` tragen `wave-004-kern` und `wave-005-iam`.

Aus der Closure von `slice-140` kommen `slice-170` (fehlende Operationen und Typen von `ObjectCommandPort`,
`ObjectQueryPort` und `ObjectInstance`), `slice-171` (Szenarien der Driving Ports ohne Träger, `OWN-ADAPTER-02`),
`slice-172` (`InitializationParticipant`) und `slice-173` (Lücken der Einstiegs-Ports: Architect-Entscheid, danach
Fälle) hinzu; die Zeile für `auditVerification` steht in `slice-136`; Fixture, Szenarien und Double von
`RecalculationJobPort` für `DISCARDED` (G-8) trägt
[`slice-241`](slice-241-verworfene-neuberechnungsauftraege-in-der-liste-pruefen.md).

Aus dem Review von `slice-139` kommt `slice-153` (Prüfwert-Fall `MSG-CT-15`, Szenarien gegen die Umsetzungen der
Driving Ports von Prozess und Messaging) hinzu; er liegt außerhalb der Welle in `wave-004-kern`, weil er die
Umsetzungen des Kerns braucht, die diese Welle nicht baut.

Reihenfolge: `slice-052` und `slice-055` ändern Signaturen in `blf-api` und gehen `slice-134` und dem Ablegen des
Signaturstands voraus; `slice-134` geht `slice-135` bis `slice-143` voraus (Gerüst für ihre Fälle); `slice-135` geht
`slice-136` voraus (`AuditChainStore`; die Rest-Slices `slice-149` bis `slice-151` gehen ihr nicht voraus), `slice-141`
geht `slice-143` voraus (Verweis-Typen und `FieldKey`; die Typen von `ProvisioningTarget` nach `SPEC-450` liefert er
nicht), `slice-144` geht `slice-145` voraus, `slice-072` geht `slice-146` und `slice-141` bis `slice-143` voraus
(`open-iam-api`); `slice-148` (Testkit-Modul der IAM-Ports,
[ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md)) geht den Fällen der
IAM-Ports in `slice-152` voraus
(`TGT-CT`, `REF-CT`, `SRC-CT`, `ISO-08`, `ISO-09`); `slice-152` (Fälle `TGT-CT`, `REF-CT`, `SRC-CT`, `ISO-08`, `ISO-09`
und Doubles) folgt `slice-148`, `slice-141` und `slice-142` und geht `slice-147` voraus; `slice-149` bis `slice-151`
(Rest von `slice-135`, `Persistence.kt` in `blf-api`) laufen nacheinander, nicht nebeneinander, und gehen `slice-147`
voraus (Signaturstand, Vollständigkeit); `slice-165` bis `slice-167`, `slice-169` und `slice-176` (Lücken und Fälle aus
`slice-138`, `slice-165` und `slice-166`; `slice-165`, `slice-166`, `slice-169` und `slice-176` starten erst, wenn die
Spezifikation die Lücken geschlossen hat) gehen `slice-147` voraus, damit der Signaturstand keine ungeklärte Form
ablegt; `slice-170` bis `slice-173` und `slice-180` gehen `slice-147` ebenso voraus (`slice-172`, `slice-173` und
`slice-180` starten erst, wenn die Spezifikation die Lücken geschlossen hat; `slice-180` folgt `slice-170`;
`slice-170` und `slice-149` ändern verschiedene Dateien in `blf-api` und laufen unabhängig; `slice-171` folgt
`slice-140`); `slice-241` folgt `slice-140` und `slice-150`. Für G-8 liegt die Festlegung bereits vor;
`slice-241` geht `slice-147` voraus. Bei gemeinsamen Testkit-Dateien laufen 241 und 173 nacheinander.
`slice-177` folgt `slice-162` und geht `slice-147` voraus; `slice-182` folgt `slice-177`, geht `slice-147`
voraus und startet erst, wenn die Spezifikation die Lücken geschlossen hat; `slice-183` folgt `slice-152`, geht
`slice-147` voraus und startet ebenso erst, wenn die Spezifikation die Lücken geschlossen hat; `slice-191` bis
`slice-193` (Folgen von `slice-163`) folgen `slice-163` und gehen `slice-147` voraus (`slice-193` startet erst, wenn
die Spezifikation die Lücken geschlossen hat); `slice-178` folgt `slice-148` und `slice-143` und geht `slice-147`
voraus; `slice-194` und `slice-195` folgen `slice-178` und gehen `slice-147` voraus; `slice-199` folgt `slice-194`, geht
`slice-147` voraus und startet erst, wenn die Spezifikation die Form des Aufbaus für einen Driving Adapter festlegt
(Lücke 5 von `slice-183`); `slice-200` folgt `slice-194`, geht `slice-147` voraus und startet erst, wenn die
Spezifikation die Lücken geschlossen hat; `slice-201` folgt `slice-194`, geht `slice-147` voraus und startet erst,
wenn die Spezifikation die Form des Aufbaus für Zeit, Stufen, Audit und Ereignisse festlegt (Lücke 5 von `slice-183`);
`slice-202` folgt `slice-197`, geht `slice-147` voraus und startet erst, wenn die Spezifikation die Form des Aufbaus
festlegt (Lücke 5 von `slice-183`); `slice-235` legt vor dem Rollenauftrags-Nachweis von `slice-202` die öffentliche
Lesesicht fest. `slice-199`, `slice-200`, `slice-201` und `slice-202` ändern dieselben Dateien in
`open-iam-testing` wie `slice-195` und `slice-197` und laufen nacheinander;
`slice-204` folgt `slice-195` und den Slices, die dieselben Dateien in `open-iam-testing` ändern (`slice-199`,
`slice-200`, `slice-201`, `slice-202`), und geht `slice-147` voraus, damit die geschlossene Liste der Ports keinen Port
ohne Fall führt; `slice-205` folgt `slice-195` und `slice-204`, geht `slice-147` voraus und startet erst, wenn die
Spezifikation die Lücken geschlossen hat; `slice-205` ändert dieselben Dateien in `open-iam-testing` wie `slice-204`,
`slice-199`, `slice-200`, `slice-201` und `slice-202` und läuft nacheinander mit ihnen; `slice-220` folgt `slice-204`,
`slice-205` und dem Entscheid von `slice-183` zur Form des Aufbaus (Mittel Herstellen, Lesen, Uhr, Hintergrundarbeit),
geht `slice-147` voraus und ändert dieselben Dateien in `open-iam-testing` wie `slice-204` und `slice-205`;
`slice-203` (dringend, Operator-Anforderung) geht `slice-147` voraus und läuft parallel zu allem, das `tools/repo/`
zu `contract-test`, Stempel und `gradle.sh` nicht berührt;
`slice-216` bis `slice-219` folgen `slice-167` und gehen `slice-147` voraus; `slice-225` folgt `slice-218` und
`slice-169`, geht `slice-147` voraus und startet erst, wenn die Spezifikation `G-218-1` bis `G-218-4` entschieden hat;
`slice-216`, `slice-239` und `slice-240` tragen die drei Fallfamilien nach der Zerlegung von `slice-216`.
Sie folgen den jeweils benannten Spec-Klärungen, laufen wegen gemeinsamer Testkit-Dateien nacheinander und gehen
`slice-147` voraus. `slice-216` startet nach den Festlegungen zur Form und Aufbewahrung der `commandId`.
`slice-216` und `slice-176` sowie
`slice-216` bis `slice-225` ändern dieselben Dateien in `blf-testing` und laufen nacheinander;
`slice-196` folgt `slice-171` und geht `slice-147` voraus; `slice-197` folgt `slice-178`, geht `slice-147` voraus
und startet erst, wenn die Spezifikation die Lücken geschlossen hat; `slice-198` folgt `slice-171`,
geht `slice-147` voraus und startet ebenso erst, wenn die Spezifikation die Lücken geschlossen hat; `slice-196` und
`slice-243` ändern dieselben Dateien in `blf-testing` und laufen nacheinander; `slice-215` folgt
`slice-192`, geht `slice-147` voraus und startet erst, wenn der Architect die Lesart zu `slice-193` G-163-2
entschieden hat; `slice-179` folgt `slice-175` und
geht `slice-147` voraus; `slice-185` bis `slice-187` (Folgen von
`slice-136`) gehen `slice-147` voraus; `slice-186` geht `slice-185` voraus.
`slice-236` bis `slice-238` folgen `slice-186` und gehen `slice-147`
voraus. Sie ändern dieselbe öffentliche Audit-Datei und laufen nacheinander.
`slice-185` startet nach `slice-186` und dem Entscheid zu G-10. `slice-187` setzt die geschlossenen Lücken der
Schlüssel- und Prüffamilien um. `slice-242` folgt `slice-187`, trägt den Kettenspeicher und geht `slice-147` voraus.
`slice-147` folgt den übrigen Port-Slices und schließt M2. `slice-245` folgt nach M2 vor der Wellen-Ablage;
`slice-162` startet mit der
Festlegung des
Architects und zieht den Signaturstand nach `SPEC-532` Nr. 6 nach, wenn `slice-147` früher ablegt. `slice-055`
baut
`validFrom` im flachen Body von `RoleAssignmentChanged.v1`, `slice-071` die Hüllform nach `SPEC-465` Nr. 1 und 2
um ihn.

Nicht in der Welle, obwohl nah am Umfang: `slice-075` (Test für Logik im Typmodul) und `slice-078` (Zonenregeln für
Audit, Pseudonym-Schlüssel und `ProcessStepPort`) liegen ohne Welle in `open/`; ob sie der Welle zugeordnet werden,
entscheidet die Roadmap.

## 5. Abhängigkeiten

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Roadmap-Struktur: fünf Abschnitte.

- Blockiert: `wave-003-persistenz` (Ports und Signaturstand, auf denen der Adapter baut), `wave-004-kern` und
  `wave-006-adapter` (diese hängt allein an `wave-002-ports`, nicht an 003 bis 005).
- Wird blockiert von: nichts außer den Triggern in §2.
- Reihenfolge innerhalb der Welle: `slice-226` liegt mit den verbindlichen Vertragsfestlegungen in `done/`, bevor
  `slice-191` erneut beginnt. `slice-147` legt den Signaturstand nach Abschluss von `slice-191` ab.
  `slice-227` beginnt nach Abschluss von `slice-191`. `slice-228` folgt auf `slice-227`.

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
- Die Szenarien der Rückführung und der Läufe, die den Kern brauchen (Ereignisse, Scanner, 501 Objekte, `REKEY_VAULT`,
  `SEC-24`; `slice-168`) — `wave-004-kern`.
- Die Log-Operation von `ObservabilityPort` (`slice-063`) — sie startet erst nach `done/` dieser Welle.
- Die IAM-Module selbst — `wave-005-iam`; hier allein ihre Ports.
- Das Annehmen der `Proposed`-ADRs — eine Entscheidung des Menschen, kein Teil dieser Welle; die Welle baut, ohne sie
  anzunehmen.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-traceability.md`
§Herkunfts-Anker für Steering-Loop-Regeln — dort die **Ruheort-Regel**: Die
beiden Zeiger unten sind so zu schreiben, wie sie vom Ruheort `done/` auflösen,
nicht vom Schreibort.

Ergebnis: [Closure-Notiz](wave-002-ports-results.md).
Zähler: [Beobachtungs-Register](../observations/).

Beobachtungs-Register bei der Eröffnung: Die Ablage führt `BEO-ALL` mit vielen Einträgen. Gesichtet ist nur der
Eintrag, der diese Eröffnung betrifft: `abweichung-gedeckt-von-proposed-adr` (verkörpert, siehe §2). Ob ein weiterer
offener Eintrag mit dieser Welle die Zahl 3 erreicht, hat die Eröffnung nicht Eintrag für Eintrag gezählt; das
leistet die Sichtung je Slice in dessen §8 und die Closure der Welle.
