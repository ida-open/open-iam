# Slice slice-183: Lücken der IAM-Vertragsfälle: Architect-Entscheid, danach Fälle

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:**
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität);
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung);
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung);
[LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen);
[LH-QA-20](../../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität);
[ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) (`Proposed`),
[ADR-0095](../../adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md) (`Proposed`),
[ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md),
[ADR-0067](../../adr/0067-port-module-und-domain-modelle.md).

**Berührte Spec-Stellen:** `SPEC-501` · `SPEC-500` · `SPEC-358` · `SPEC-450` · `SPEC-299` · `SPEC-304` · `SPEC-300`

**Verantwortlich:** open-iam-w1 (Zweig slice-183)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-04.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Lücken, die `slice-152` bei den Fällen `REF-CT`, `SRC-CT`, `ISO-08`, `ISO-09` und `TGT-CT` als
„Architect-Frage, Träger offen“ benannt statt gebaut hat, stehen in der Spezifikation fest, und Fälle, Doubles und
Sichtbarkeit in `blf-testing` und `open-iam-testing` folgen ihr, soweit die Festlegung am Port sichtbar ist. Der
Architect entscheidet je Lücke, das Lastenheft zuerst
([LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen),
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)); wo es schweigt,
schärft die Spezifikation und kennzeichnet die Lesart. Die Lücken (Quelle: Plan `slice-152` §3, Spalten „Spec-Lücken“
1 bis 9 und die Frage zur Sichtbarkeit; die Verifikation `docs/reviews/2026-12-04-slice-152-verifikation.md` V-3
nennt den fehlenden Träger):

1. `REF-CT-03` (`SPEC-501` Nr. 11): ob das Paar mit Attributtyp als OID und das mit maskiertem Komma als wahrer Fall
   „dieselbe Schreibweise“ ist; ein OID-Typ ohne Schema-Kenntnis ist nach `SPEC-501` Nr. 4 c) nicht als derselbe
   erkennbar. Der Fall führt das OID-Paar heute als Teil-Vermerk.
2. `REF-CT-02` (`SPEC-501` Nr. 6): der Ausgang je Reference nach `STOP` aus `lockShared`; `ReferenceOutcome` kennt
   keinen Wert dafür, der Fall verlangt allein „kein schreibender Aufruf“.
3. `SourceRecord.position` (`SPEC-358` Nr. 1): Beginn, Schritt und Eindeutigkeit der Zählung; der Fall ordnet nach
   `position` und prüft sie nicht.
4. `SRC-CT-03` (`SPEC-500`): der Code beim Abbruch während des Lesens; der Fall verlangt einen der vier
   `SOURCE_*`-Codes, nicht einen bestimmten.
5. Form des Aufbaus für einen Driving Adapter (`SPEC-299` Nr. 2 d), `SPEC-304` Nr. 1): wie der Aufrufer dem Harness
   Principal, Mandant, Aussteller und Konfiguration übergibt und wie der Harness einen `IssuerRejectionPort` übergibt
   und seine Aufrufe liest, damit die Aufruf-Hälfte von `ISO-09` baubar wird; dazu, was als Begründung der
   Konfiguration „alle“ zählt (`SPEC-300` Nr. 2 e): leer, Leerzeichen). `AdapterCall` und `DrivingAdapterHarness` sind
   heute Bau-Setzung von `slice-152`. Der Entscheid zu dieser Lücke ist **gemeinsam mit Lücke 1 von
   [slice-197](../done/slice-197-luecken-der-rollen-zuweisungs-angebots-und-grant-ports-architect-entscheid-danach-faelle.md)
   zu treffen**: die Form der Mittel des Aufrufers im Aufbau der Rollen-, Zuweisungs-, Angebots- und Grant-Ports
   (Zustand lesen, verstellbare Uhr, `IamBackgroundWorkPort`); beide betreffen dieselbe Stelle der Spezifikation
   (`SPEC-299` Nr. 2 d)). Die Reste, die auf diesen Entscheid warten, trägt
   [slice-202](../in-progress/slice-202-reste-der-ports-von-zugriff-und-rollen-zustand-lesen-zeitsteuerung-mandanten-szenario-und-grant-berechtigung.md);
   dieser Slice entscheidet allein, `slice-202` baut.
6. `TGT-CT-04` (`SPEC-450` Nr. 10): die Zahl der Aufrufe von `beforeWrite` je `apply`; ein Ziel mit einem Aufruf
   macht „STOP beim zweiten Aufruf“ zum Teil-Fall.
7. `TGT-CT-01` (`SPEC-450` Nr. 5 gegen Nr. 7): bei mehr als einem Treffer `MATCH_AMBIGUOUS`, ob zusätzlich `failure`
   mit `AMBIGUOUS` steht; der Fall prüft `failure` dort nicht.
8. `TGT-CT-06` (`SPEC-450` Nr. 10): das Ergebnis der Wiederholung (`ALREADY_PRESENT` oder `ACCEPTED`); der Fall prüft
   es nicht.
9. `REF-CT-01` (`SPEC-501` Nr. 5): der Wert von `ReferenceHolder.value` des Eintrags an `formerDn` und der Vergleich
   „nach der Matching-Rule des Attributs“, für den kein Eintrag in anderer Schreibweise einen Fall hat.
10. Sichtbarkeit von `runCases`, `oracle` und `ContractCase` in `blf-testing` (`internal`) und die Kopie `IamCases.kt`
    in `open-iam-testing`: öffentlich machen (die Kopie entfällt) oder die Kopie behalten und per Test an die Vorlage
    binden; die Kopie driftet, bis es entschieden ist.

**Geprüft vor dem Schnitt, nicht doppelt getragen:** `slice-185` führt die Szenarien der Driving Ports des Audits und
der Aussteller und nennt `ISO-08` und `ISO-09` als `slice-152` zugehörig; die Form des Aufbaus (Lücke 5) trägt er
nicht. `slice-187` trägt G-8 (`ISO-01` des Ports `audit-key` und die Liste der Isolationsfälle in `SPEC-304` Nr. 1) an
derselben Stelle der Spezifikation; beide Entscheide gehören zusammen, die Lücken sind verschieden. `slice-173` und
`slice-182` nennen keine dieser Lücken. Die Angleichung von `ProvisioningTarget` (`checkMapping`, `listAccounts`,
`runDate`, `lockShared`, `attributes`) trägt `wave-005-iam`.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Festlegung selbst — sie ist eine Änderung der Spezifikation und gehört dem Architect; dieser Slice ändert keine
  Stelle der Spezifikation und startet erst, wenn sie auf `main` liegt.
- Die Fälle, die `slice-152` gebaut hat — sie bleiben; dieser Slice trägt nur, was dort mangels Festlegung als
  Teil-Fall oder als „benannt statt gebaut“ steht.
- Die Audit-Hälfte von `ISO-09` (`ISSUER_TENANT_REJECTED`, `ISSUER_REJECTION_LIMIT`, Sammelereignis) — sie braucht die
  Umsetzung von `IssuerRejectionPort` in `blf-security` (`wave-004-kern`) und `slice-179`; hier allein die
  Aufruf-Hälfte.
- Der Bau der Mittel des Aufrufers für Zugriff, Rollen und Governance (`FixtureClock`, `FixtureReads`,
  `FixtureRights`, `FixtureTenants`, `work`, `deputyship`, `leave`, `changeManager`) — der Slice legt ihre Form fest
  (Lücke 5, Tabelle „Form der Mittel“ in §3), baut sie aber nicht; Fall, Verletzung und Double dazu liefern
  `slice-199`, `slice-201` und `slice-202`, je der Slice, der das Mittel zuerst braucht. DoD-Zeile 2 gilt für die
  Festlegungen, deren Fall dieser Slice trägt.
- Die Fälle, die Typen von `open-iam-api` verlangen (`TGT-CT-07` bis `-10`, `-13`, `-15`, Rest von `-11`, `-12`, `-14`)
  — `wave-005-iam`.
- Eine Änderung des Lastenhefts — der Architect prüft es zuerst; braucht eine Lücke eine Zusage, die dort fehlt, ist
  das ein Change Request mit Version-Bump und eine eigene, reviewte Änderung, nicht Teil dieses Slice.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Die Lücken 1 bis 10 stehen fest: 1 bis 4 und 6 bis 9 in `SPEC-501`, `SPEC-358`, `SPEC-500` und `SPEC-450`, 5 in
      `SPEC-299` Nr. 2 d) bzw. `SPEC-304` Nr. 1 (zusammen mit Lücke 1 von `slice-197`), 10 als Entscheid zur
      Sichtbarkeit (Architect, Lastenheft zuerst, mit Lesart-Kennzeichnung je Lücke).
- [x] Je Festlegung, die am Port sichtbar ist, ein Fall oder eine Schärfung eines Falls in `open-iam-testing` bzw.
      `blf-testing` mit einer Verletzung, die ihn und nur die Fälle färbt, die dieselbe Zusage prüfen; die Teil-Vermerke
      von `slice-152` fallen weg, wo die Festlegung sie schließt; die Sichtbarkeit folgt dem Entscheid zu Lücke 10, und
      bleibt die Kopie `IamCases.kt`, bindet ein Test sie an die Vorlage.
- [x] Doku und Register: Teil-Vermerke in `docs/developer/bauen-und-testen.md` nachgezogen, die Zeile von
      `make contract-test` in `harness/README.md` bei geänderter Bindung.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` | update (Architect) | die Festlegungen in `SPEC-501`, `SPEC-358`, `SPEC-500`, `SPEC-450`, `SPEC-299`, `SPEC-304`; nicht dieser Lauf |
| `iam/testing/open-iam-testing/src/main`, `src/test` | update | Fälle `REF-CT`, `SRC-CT`, `ISO-09`, `TGT-CT`, Aufbau des Driving Adapters, Doubles und Katalog der Verletzungen |
| `blf/testing/blf-testing/src/main` | update | nur, wenn der Entscheid zu Lücke 10 `runCases`, `oracle` und `ContractCase` öffentlich macht |
| `docs/developer/bauen-und-testen.md`, `harness/README.md` | update | Teil-Vermerke und Zeile von `make contract-test`, soweit die Bindung sich ändert |
| `docs/user/eigenen-adapter-schreiben.md` | update | Pflichten, die die Fälle jetzt verlangen (mehrere Treffer ohne `failure`, `position`, Abbruch, `STOP`, Wiederholung der Anlage, „alle“ mit leerer Begründung) |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

Welche Datei ein Entscheid berührt, ergänzt der Implementer nach der Festlegung; fällt eine Lücke ohne Wirkung am Port
aus, steht sie als Teil-Vermerk.

**Entscheide des Architect zu Liefer-Punkt 1** (Lastenheft zuerst:
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen),
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) und
[LH-QA-20](../../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität)
schweigen zu allen zehn Lücken; ein Change Request ist nicht nötig. Die Spezifikation schärft; wo sie
Text ergänzt, den keine Stelle trug, steht „Lesart der Spezifikation“ im Wortlaut der Stelle). Die Nummern sind die
aus §1:

| Lücke | Stelle | Entscheid | Folge im Code |
|---|---|---|---|
| 1 | `SPEC-501` Nr. 4 c), Nr. 11 `REF-CT-03` | Ein OID-Typ gegen den Namen desselben Typs ist **nicht** dieselbe Schreibweise (`within` ist falsch: ohne Verbindung und ohne Schema des Verzeichnisses); dieselbe OID auf beiden Seiten ist gleich; ein maskiertes Komma trennt keine RDN | Paar OID gegen Name in der Liste der falschen, Paar mit derselben OID in der Liste der wahren; der Teil-Vermerk „ohne OID-Paar“ entfällt |
| 2 | `SPEC-501` Nr. 6, `REF-CT-02` | Nach `STOP` aus `lockShared`: kein schreibender Aufruf, `KEPT` mit `failure` der Klasse `RETRYABLE` und einem `reasonCode`; weder `REMOVED` noch `NOT_FOUND` | Orakel am Ausgang nach `STOP`; Verletzung: das Double meldet `REMOVED` oder `NOT_FOUND` nach `STOP` |
| 3 | `SPEC-358` Nr. 1, `SRC-CT-01` | `position` beginnt bei 1, wächst um 1, keine fehlt, keine doppelt, auch nicht bei `defect` | `SRC-CT-01` prüft `position` je Datensatz 1 bis n; Verletzung: Beginn bei 0, Lücke, Doppel |
| 4 | `SPEC-358` Nr. 1, `SPEC-500` `SRC-CT-03` | Der Abbruch während des Lesens ist `SOURCE_UNAVAILABLE` (Quelle weg), nicht `SOURCE_FORMAT_INVALID` | Orakel des vierten Aufbaus verlangt `SOURCE_UNAVAILABLE`; Verletzung: der Abbruch meldet einen anderen Code |
| 5 | `SPEC-299` Nr. 2 d), `SPEC-304` Nr. 1, `SPEC-300` Nr. 2 e) | Form der Mittel des Aufrufers: Aufbau mit Port, Fixture und `work`; sechs Arten von Mitteln; Ersatz des `IssuerRejectionPort` aus dem Testkit; Begründung „alle“ ist nicht leer und nicht allein Leerraum (Tabelle unten) | Tabelle „Form der Mittel“ unten |
| 6 | `SPEC-450` Nr. 6 b), `TGT-CT-04` | Die Zahl der Aufrufe von `beforeWrite` ist die der schreibenden Aufrufe des Connectors, nicht festgelegt; der zweite Lauf ist bei einem Ziel mit einem Aufruf nicht anwendbar und der Fall berichtet `teil` | Bestand (`stopNote`) trägt es; keine Änderung am Fall |
| 7 | `SPEC-450` Nr. 5, `TGT-CT-01` | Mehr als ein Treffer: alle in `matches`, `failure` ist `null`; `MATCH_AMBIGUOUS` bildet das Framework aus der Zahl | `TGT-CT-01` prüft `two.failure == null`; Verletzung: `failure` `AMBIGUOUS` neben zwei Treffern |
| 8 | `SPEC-450` Nr. 6 a), `TGT-CT-06` | Die Wiederholung der Anlage nach verlorener Antwort endet mit `ALREADY_PRESENT`, ohne zweites Objekt, mit dem festgehaltenen Nachweis | `TGT-CT-06` prüft `outcome == ALREADY_PRESENT`; Verletzung: `ACCEPTED` mit zweitem Objekt |
| 9 | `SPEC-501` Nr. 5, `REF-CT-01` | `value` des Halters am `formerDn` ist dieser Distinguished Name, wie der Aufruf ihn nennt; bei Namen der gefundene Name; verglichen wird nach der Matching-Rule des Attributs der Reference; ein DN-Attribut mit `formerDn` in anderer Schreibweise ist ein Fund | `REF-CT-01`: vierter Lauf mit Eintrag in anderer Schreibweise (Typnamen, Groß- und Kleinschreibung der Werte von `cn`, `dc`, `ou`), `value` des Halters am `formerDn`; Verletzung: Vergleich zeichengleich |
| 10 | `SPEC-299` Nr. 2 e), [ADR-0095](../../adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md) Nr. 6 | `runCases`, `ContractCase`, `oracle` in `blf-testing` werden öffentlich; die Kopie `IamCases.kt` entfällt; es gibt keine Bindung per Test, weil es keine zweite Fassung gibt | Sichtbarkeit ändern, `runIamCases` und `IamCase` durch die öffentlichen ersetzen, `expectCode` und `days` in eine eigene Datei; Test in `blf-testing`, dass die drei öffentlich sind |

**Akzeptierte Negative (kein Folgeslice):** (a) Namen in anderer Schreibweise (Lücke 9): Die Matching-Rule eines
Namensattributs hängt vom Schema des Verzeichnisses ab, das der Aufbau des Falls nicht kennt; der Fall trägt dazu den
Teil-Vermerk „Namen in anderer Schreibweise nicht geprüft“. Der Blindfleck ist einmalig und harmlos: Der Vergleich ist
nie großzügiger als das Verzeichnis (`SPEC-501` Nr. 4 c)). (b) Der OID-Typ gegen den Namen ist `falsch`, auch wo ein
Connector die Zuordnung kennt: Die Folge ist `ACCESS_DENIED` bzw. kein Fund, nie ein Fund über die Basis hinaus; der
Betreiber nennt Basen in der Namensform. (c) Der Wortlaut des `reasonCode` nach `STOP` bleibt dem Connector.

**Form der Mittel (Lücke 5 und Lücke 1 von `slice-197`), öffentliche API von `open-iam-testing`**
([ADR-0095](../../adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md)); die Namen sind die der
Spezifikation, Signaturen setzt der Slice, der das Mittel zuerst braucht:

| Mittel (Art) | Form | Wer braucht es |
|---|---|---|
| Uhr (c) | Teil `FixtureClock` mit `setNow(at: Instant)`, auch rückwärts; `reset()` stellt `FIXED_NOW` | `slice-199`, `slice-201`, `slice-202` |
| Hintergrundarbeit (d) | Konstruktorparameter `work: IamBackgroundWorkPort` des Aufbaus, hinter `fixture`; Aufbau mit `work` allein für Ports, deren Fall Fälliges auslöst | `slice-199` (`GOVERNANCE_DUE`), `slice-201` (`GOVERNANCE_DUE`), `slice-202` (`ROLE_RECALCULATION`, `ASSIGNMENT_DUE`) |
| Lesen (b) | Teil `FixtureReads` mit `auditEvents(): List<AuditEventDraft>` (Kettenreihenfolge), `outbox(): List<OutboxEntry>` (ungesendet), `recalculationJobs(): List<RecalculationJobView>`; je Mandant über `forTenant`; Datensatz-Sichten nach dem Muster von `GrantRecord` für Vertretung, Ausnahme, Anfrage, Kampagne, wo der Port keine Sicht liefert | `slice-201`, `slice-202`; `slice-199` für den Zustand der Kampagne |
| Herstellen (a), zweiter Mandant | Teil `FixtureTenants` mit `forTenant(tenantId: String): AccessFixture`; `this` ist A | `slice-202` (Mandanten-Szenario von `access-grant`) |
| Herstellen (a), Governance | `GovernanceFixture.deputyship(representedId, deputyId, validFrom, validTo): UUID` (wirksam); Stufen, `owners` und benannte Zustimmende über `AccessFixture.role(definition)` (`approvalStages`, `owners`), Vorgesetzte über `manager` | `slice-199` |
| Auslösen (e) | `GovernanceFixture.leave(identityId)` (Übergang nach `DISABLED` mit `LEFT`), `changeManager(identityId, managerId)`; beide über den Weg des Frameworks | `slice-201` |
| Berechtigung (f) | Teil `FixtureRights` mit `allow(actor: Actor, action: String, on: ResourceRef)` mit `ResourceRef.Object(id)` und `ResourceRef.Relation(sourceId, relationTypeId, targetId)`; ein Kontext ohne die Aktion in `permissions` trägt sie | `slice-202` (`GRT-SC-03`, Mandanten-Szenario), `slice-199` für Berechtigungen am Objekt, wo ein Szenario sie braucht |
| `IssuerRejectionPort` (Driving Adapter) | `RecordingIssuerRejections : IssuerRejectionPort` im Testkit (`calls()`, `clear()`); `DrivingAdapterSubject(adapter, rejections)`; `AdapterCall` trägt `correlationId`; `ISO-09` prüft je Abweisung am Aussteller einen Aufruf mit `issuer`, `principalId`, `tenantId` B, `correlationId` | `slice-183` selbst (Lücke 5) |
| Konfiguration „alle“ | `ISO-09` weist „alle“ mit leerer und mit nur aus Leerraum bestehender Begründung ab (zwei Läufe neben „ohne Angabe“, „beide“, „leere Liste“) | `slice-183` selbst |

**Form der Schnittstelle (Zweitlesen F-1):** `AccessFixture` behält seine zehn Funktionen (Herstellen) und erbt von den
vier Teilen `FixtureClock` (1 Funktion), `FixtureReads` (3), `FixtureRights` (1) und `FixtureTenants` (1); sie zählen je
Interface (`SPEC-181`, Wert 11), die Vereinigung ist `AccessFixture`. `GovernanceFixture` führt selbst `manager`,
`assignmentWith`, `endGrant`, `assignmentVersion`, `sodRule`, `deputyship`, `leave` und `changeManager` (8). Der
Implementer **baut** die Teil-Interfaces, sobald er das erste Mittel dieser Art braucht, und lässt `AccessFixture`
**nie** eine Funktion über die zehn hinaus selbst deklarieren; **lässt** jede Ausnahme in
`tools/repo/solid/ausnahmen.txt`
und jede Änderung der Schwelle. `make solid-check` hält es (Zeile in der Fitness Function der ADR). Wächst ein Teil über
11, wird er geteilt.

**Berichtswert `teil`** (Zweitlesen F-3): in der Spezifikation definiert (Nr. 2 c)); der Fall `TGT-CT-04`
berichtet ihn wie
bisher. **Ort von `RecordingIssuerRejections`** (F-7): `open-iam-testing`. **Offen (F-5, Träger `slice-147`):** ob der
ABI-Vergleich `blf-testing` heute erfasst; die Entscheidung hängt nicht davon ab, `slice-147` stellt es beim
Signaturstand
fest. **Operator-Fragen (F-4):** (1) Bestätigt der Operator die Lesart, dass „alle“ mit leerer oder nur aus Leerraum
bestehender Begründung auch bei einem eigenen Adapter abzuweisen ist (`SPEC-300` Nr. 2 e))? (2) Bleibt die Lesart „OID
gegen Name ist falsch“ und `position` ab 1?

**Wer baut die gemeinsamen Mittel (Uhr, Lesen, `forTenant`, `allow`):** der Slice, der sie als erster braucht und
startet; jeder weitere nutzt sie und baut sie nicht doppelt (die Slices ändern dieselben Dateien und laufen nie
gleichzeitig, §4). Die Schnittstellen wachsen additiv; ein Double, das ein Mittel noch nicht trägt, wirft nicht,
sondern der Aufbau, der es braucht, ist der erste, der es umsetzt.

**Was danach baubar ist:** `slice-199` (Fixture für Stufen, Kampagne und Zeit: `setNow`, `work` mit `GOVERNANCE_DUE`,
`deputyship`, Stufen über `role`); `slice-201` (Zeitsteuerung `EXPIRED`, Lebenszyklus und Wechsel der Vorgesetzten über
`leave` und `changeManager`, Audit und Ereignisse über `auditEvents` und `outbox`, Meldung nach Ablauf); `slice-202`
(Neuberechnungsauftrag, Audit und Ereignisse der vier Ports, Zeitsteuerung von Zuweisung und Zugriff, Mandanten-Szenario
und Bindung von `GRT-SC-03` über `forTenant` und `allow`); Lücke 1 von `slice-197` ist damit beantwortet. Nicht baubar
bleibt, was einen Code braucht, den `ErrorCode` nicht führt (`wave-005-iam`), und die Entscheidung durch die Systemrolle
`security-officer` (Frage 6 von `slice-194`, `slice-200`).

**Umsetzung durch den Implementer (Liefer-Punkte 2 und 3), in dieser Reihenfolge:**

1. `blf-testing`: `runCases`, `ContractCase`, `oracle` öffentlich (Lücke 10), Test auf den Modifikator;
   `open-iam-testing`: `IamCases.kt` entfällt, `expectCode` und `days` in eine eigene Datei, alle Aufrufer auf die
   öffentlichen Namen.
2. Die Lücken 1 bis 4 und 6 bis 9 in `TargetReferencesContract`, `IdentitySourceContract` und
   `ProvisioningTargetContract` nach der Tabelle oben; je Zusage eine Verletzung im Katalog (Mengengleichheit in
   `ViolationTests`), die Teil-Vermerke streichen, wo die Zeile es schließt.
3. Lücke 5, Teil Driving Adapter: `RecordingIssuerRejections`, `correlationId` im Aufruf, `DrivingAdapterSubject` mit
   dem Ersatz, Läufe für „alle“ mit leerer und Leerraum-Begründung, Aufruf von `record` in `ISO-09`; im Double der
   Aufruf je Abweisung am Aussteller; Verletzung: kein Aufruf, doppelter Aufruf, falsche `tenantId`. Der Teil-Vermerk
   von `ISO-09` nennt danach allein Ereignis und Sammelereignis.
4. Lücke 5, Teil Mittel für Zugriff, Rollen und Governance: nicht in diesem Slice; `slice-199`, `slice-201` und
   `slice-202` bauen sie in der Form der Tabelle.
5. `docs/developer/bauen-und-testen.md` und `harness/README.md` nachziehen (Teil-Vermerke, Zeile von `make
   contract-test`, keine Zahl aus dem Bestand).

**Dateien nach dem Beleg der Durchstiche** (`AGENTS.md` §6; Beleg: `make durchstich`, `make durchstich-keycloak` und
`make durchstich-ganzer-weg` Exit 0, von `open-iam-w1` gefahren auf `main` `eedf5d53`, das alle Bau-Commits des Slice
enthält). `git diff --name-only eedf5d53..b1c75876` nennt außerhalb von Markdown, `docs/`, `spec/` und `stempel/`:

- `blf/ports/blf-api/src/main/…/Errors.kt` und `…/src/test/…/ErrorCodeTest.kt` — ein neuer Wert
  `IDENTITY_CONTEXT_MISMATCH` am Ende des Enums, eingebracht von `slice-218`. Die Dateien liegen als einzige im Pfad
  der Referenzanwendung (sie hängt von `blf-api` ab). Der Beleg dafür ist die Closure von `slice-218`: Die drei
  Durchstiche liefen dort mit Exit 0 auf `9f8bef86`, das `eedf5d53` enthält und auf `main` liegt; die Verifikation fand
  keinen ordinal-, `values`- oder `entries`-basierten Zugriff auf `ErrorCode` in Produktivcode. Auf dem Stand dieser
  Closure sind die Durchstiche nicht neu gelaufen.
- Dateien unter `blf/testing/` und `iam/testing/` (Testkits, von `slice-217`, `slice-218`, `slice-204`, `slice-182` und
  der Nacharbeit dieses Slice). Die Referenzanwendung hängt weder von `blf-testing` noch von `open-iam-testing` ab
  (`referenzanwendung/build.gradle.kts`); sie liegen nicht im Weg der Durchstiche.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die Spezifikation auf `main` schließt die Lücken 1 bis 10, `slice-152` liegt in
`done/`, und kein Slice, der dieselben Dateien in `open-iam-testing` oder `blf-testing` ändert, liegt in
`in-progress/`. Der Slice geht `slice-147` voraus, damit der Signaturstand keine ungeklärte Form ablegt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Festlegungen ändern mehr als zwei Familien
  (Referenzen, Quelle, Driving Adapter, Ziel); der Slice teilt sich dann nach Familie.
- `in-progress` → `open` (blockiert — Carveout?): Der Architect legt eine der Lücken anders fest, als ein Fall von
  `slice-152` sie auslässt oder liest, und ändert damit eine `SPEC-*` der Fälle.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Der Architect entscheidet eine Lücke anders, als ein Fall von `slice-152` sie auslässt oder liest; Fälle und Doubles
  von `slice-152` sind dann nachzuziehen — **Ausgang:** eingetreten und erledigt: Fälle und Doubles sind nachgezogen
  (`REF-CT-03`, `REF-CT-02`, `SRC-CT-01`, `SRC-CT-03`, `TGT-CT-01`, `TGT-CT-06`, `ISO-09`).
- Eine Festlegung ist am Port nicht sichtbar (etwa die Zahl der `beforeWrite`-Aufrufe bei einem Ziel mit einem
  Aufruf); sie steht als Teil-Vermerk statt als Fall — **Ausgang:** eingetreten: `TGT-CT-04` berichtet `teil`, und
  `REF-CT-01` führt „Namen in anderer Schreibweise nicht geprüft“; beide stehen als akzeptierte Negative in §3.
- Die Lesarten, die der Operator noch nicht bestätigt hat — „alle“ mit leerer oder nur aus Leerraum bestehender
  Begründung wird auch bei einem eigenen Adapter abgewiesen (`SPEC-300` Nr. 2 e)), ein OID-Typ gegen den Namen
  desselben Typs ist nicht dieselbe Schreibweise, `position` beginnt bei 1 —, die Fälle und die Anwenderdokumentation
  binden, während [ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) und
  [ADR-0095](../../adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md) `Proposed` sind — **Ausgang:**
  weiter offen, Träger Operator-Entscheidung (Bestätigung der Lesarten und Annahme beider ADRs). Kippt eine Antwort,
  kippen Fall, Verletzung und Anwenderdokumentation je Lesart zugleich; die Lesart steht in der Spezifikation
  gekennzeichnet.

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

- **Was hat funktioniert:** Der Architect schloss alle zehn Lücken vor dem Bau, das Lastenheft schwieg zu allen und
  blieb unberührt; die Spezifikation trägt je Lücke die Lesart-Kennzeichnung. Spezifikation (Zweitlesen w3, andere
  Maschine), Bau, Review und Verifikation liefen je in frischem Kontext. Vier Mutationen der Verifikation (M-A, M-B,
  M-D, M-E) färbten genau die vorgesehenen Fälle; M-D belegt, dass `OneRunnerTest` rot werden kann. `runCases`,
  `ContractCase` und `oracle` sind öffentlich, die Kopie `IamCases.kt` entfällt, `make solid-check` blieb ohne
  Ausnahme und ohne Schwellenänderung. `slice-199`, `slice-201` und `slice-202` sind entsperrt, Lücke 1 von
  `slice-197` ist beantwortet.
- **Was ging anders als geplant:** Der Review fand zwei MEDIUM: Die Anwenderdokumentation nannte nicht, was die
  Pflichtfälle jetzt verlangen (F-1, behoben in `2943efc9`), und die Fitness-Zeile von
  [ADR-0095](../../adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md) trug den Schutz gegen eine
  zweite Fassung nicht (F-2, im Code durch `OneRunnerTest` behoben, in der ADR-Zeile bei der Closure). Das Zweitlesen
  fand die Schwelle der Schnittstellenbreite nicht im Entscheid (w3 F-1, Teil-Interfaces in Spezifikation und §3).
  Die Verifikation fand sieben LOW und drei INFO, keinen HIGH oder MEDIUM: V-3 (Lesart der Wiederholung ohne
  Kennzeichnung) und V-5 (`REF-CT-01` strenger als die Prosa zu den Matching-Rules) behob der Architect in `48f81cd1`;
  V-1, V-4, V-6, V-7 und V-8 zog die Closure nach (Träger in `slice-147` §1 und in der Doku-Zeile der DoD von
  `slice-202`, Fitness-Zeile von
  [ADR-0095](../../adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md),
  Ausschluss in §1, Namen der Hilfen in `slice-199`); V-2 steht als Risiko in
  §6; V-9 ist eine KDoc-Zeile von 121 Zeichen in `src/test` und bleibt beim Implementer (INFO, kein Fix durch den
  Planner). Review F-4 (Randform des Leerraums, nur `" \t "` geprüft) und F-5 (`expectCode` steht noch zweimal) bleiben
  INFO ohne Träger: kein Fall hängt davon ab.
- **Grenze des Belegs (V-10):** Kein Adapter außer den Testdoubles läuft gegen die geänderten Fälle; `KeycloakTarget`
  ist nicht an `ProvisioningTargetContract` gebunden. Die Aussage von
  [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität), die Fälle bestünden bei
  Erfüllung des Vertrags, ist hier allein an den Doubles belegt; ein Adapter mit eigener Matching-Regeltabelle ist der
  Fall, den erst ein echter Connector zeigt (V-5). Die Grenze trägt `wave-005-iam`, sie ist keine Lücke dieses Slice.
- **Beleg:** `make gates` Exit 0 auf `d8d66c65` (`contract-test`: 473 Fälle `PASS`, 0 `FAIL`, `blf-testing` 358,
  `open-iam-testing` 115; Stempel von dem Lauf unverändert); die Closure ändert danach allein Markdown unter `docs/`.
  Durchstiche: `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` Exit 0 von w1 auf `main`
  `eedf5d53`; die Dateien danach stehen in §3 — die zwei von `blf-api` belegt die Closure von `slice-218` (Durchstiche
  Exit 0 auf `9f8bef86`), die Testkits liegen nicht im Weg der Durchstiche. Auf dem Stand dieser Closure sind sie nicht
  neu gelaufen.
- **Berichte:** [Review](../../../reviews/2026-12-04-slice-183.md),
  [Zweitlesen der Spezifikation](../../../reviews/2026-12-04-slice-183-spec-zweitlesen.md),
  [Verifikation](../../../reviews/2026-12-04-slice-183-verifikation.md).
- **Steering-Loop-Eintrag:** **Geschärfte Regel für den nächsten Lauf (gezählt, nicht verkörpert):** Nennt ein Plan
  einen Träger für eine offene Frage (`slice-147` für den ABI-Umfang) oder verweist ein ADR auf eine Folgepflicht
  (Anwenderdoku je Port), trägt der Planner die Frage im Plan des Trägers ein, bevor der Slice nach `done/` geht — der
  Träger weiß es sonst nicht (Träger benannt, Träger weiß es nicht). Und: Hat der Plan eine DoD-Zeile mit „je
  Festlegung … ein Fall“, nennt §1 den Ausschluss der Festlegungen, deren Fall ein Folge-Slice baut. Es wurde nichts
  verkörpert, deshalb steht kein Feld `liegt in`.
- **Beobachtungs-Register (`../observations/`):** Je ein Auftreten, `evidence/slice-183.md`:
  - `BEO-ALL/trigger-nennt-slice-der-ihn-nicht-traegt` (V-1), `BEO-ALL/lesart-ohne-kennzeichnung-im-text` (V-3),
    `BEO-ALL/doku-nennt-festlegung-der-spezifikation-nicht` (Review F-1) und
    `BEO-ALL/test-belegt-nicht-was-sein-name-sagt` (Review F-7) erreichen damit je **3×**; sie stehen `offen`, der
    Ausgang gehört dem Lese-Schritt der Closure von `wave-002-ports`.
  - `BEO-ALL/pflichtfall-widerspricht-der-zusage` (V-5, Review F-3), `BEO-ALL/folgepflicht-einer-adr-ohne-traeger`
    (V-7), `BEO-ALL/dod-sagt-ungebautes-zu` (V-6), `BEO-ALL/zeile-ueber-120-ausserhalb-src-main` (V-9) und
    `BEO-ALL/randwert-ohne-fall` (Review F-4).
  - Ohne Register-Eintrag, je ein Auftreten ohne Klasse: V-2 (offene Bestätigung ohne Ausgang im Plan, jetzt Risiko in
    §6), V-4 und Review F-2 (Fitness-Zeile trägt den Träger der Prüfung nicht), V-8 (Folgeplan trägt entfallenen
    Namen), V-10 (Grenze des Belegs, nur Doubles), Review F-5 (`expectCode` zweimal), F-6 (Pflichtfall vor Bestätigung
    der Lesart; §6) und die Klassen des Zweitlesens (Berichtswert ohne Definition, Wirkung auf ABI-Umfang nicht
    belegt, Spec-Festlegung vor Annahme der tragenden ADR).
- **Folge-Slices:** keine neuen. Die Träger der Befunde: ABI-Umfang `slice-147` (§1), Anwenderdokumentation je Port
  `slice-202` (Doku-Zeile der DoD), Bau der Mittel `slice-199`, `slice-201`, `slice-202`; die Lesarten und die Annahme
  von [ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) und
  [ADR-0095](../../adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md) liegen beim Operator.
- **Risiken aus §6:** siehe die Ausgänge dort — zwei erledigt (eingetreten und nachgezogen, Teil-Vermerke), eines weiter
  offen (Lesarten beim Operator).

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** Register durchgegangen: `BEO-ALL/spec-luecke-ohne-traeger` (offen):
jede Lücke trägt diesen Slice als Datei; `BEO-ALL/uebergebener-befund-ohne-traeger` (verkörpert): die Lücken von
`slice-152` stehen hier, nicht als „Vorschlag“; `BEO-ALL/pflichtfall-widerspricht-der-zusage` (offen): ein Orakel
bleibt innerhalb der Festlegung.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
