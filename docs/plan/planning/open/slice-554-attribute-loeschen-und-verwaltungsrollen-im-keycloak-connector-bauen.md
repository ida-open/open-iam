# Slice slice-554: Attribute, Löschen und Verwaltungsrollen im Keycloak-Connector bauen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** `wave-006-adapter` (geplant, [Roadmap](../in-progress/roadmap.md#nächste-wellen)); die Zeile der Welle
nennt den Keycloak-Connector und die Angleichung von `ProvisioningTarget` an `SPEC-450`.

**Bezug:** [LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) (Abbildung,
Leaver mit Löschen, Service-Accounts f)) · [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung)
(Zielvorgabe mit Attributen, Löschen nur mit `allowDelete`) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) (Felder des Ports) ·
[ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md) (Signaturstand) ·
[ADR-0120](../../adr/0120-provisionierung-als-optionale-blf-bibliothek.md) (Lage der Provisionierung).

**Berührte Spec-Stellen:** `SPEC-220` Nr. 2 (Löschen), Nr. 5 (Lebenszyklus, `allowDelete`), Nr. 6 (Vergleich der
Stammdaten der Abbildung), Nr. 8 e) (nie löschen) und g) (Rolle aus `realm-management`, Verwaltungsrechte) ·
`SPEC-450` Nr. 2 (`TargetObject.attributes`, `ObservedObject.attributes`, `serviceAccount`, `administrativeRights`),
c) und f) · `SPEC-408` Nr. 7 d) (2) (Bildung der Zielvorgabe) · `TGT-CT-12` Fall 1 und 2 (Keycloak) · `KC-E2E-009`
(gelesen, nicht gefahren) · [ARC-050](../../../../spec/architecture.md#arc-050) (Keycloak-Connector).

**Verantwortlich:** —

**Autor:** Claude (Planner, Closure von slice-551). **Datum:** 2026-12-18.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der Keycloak-Connector hält die drei Teile von `SPEC-220`, die er heute als Grenze im KDoc von
`KeycloakTarget` führt: Er schreibt und vergleicht die Attribute der Abbildung (Nr. 6), er löscht einen Benutzer allein
auf einen Löschauftrag mit `allowDelete` und weist einen Löschauftrag ohne `allowDelete` oder für einen Service-Account
vor dem Aufruf ab (Nr. 5, Nr. 8 e)), und er ordnet einem Service-Account nie eine Rolle des Clients `realm-management`
zu und meldet dessen Verwaltungsrechte im Vorab-Abgleich, damit das Framework die Zielvorgabe nach `SPEC-450` Nr. 2 f)
zurückhält (Nr. 8 g)).

**Anlass:** slice-551, Nachverifikation V-7 und Nachschau N-2: Für diese drei Teile nannte §3 von slice-551 „ohne
Träger in `open/` oder `next/`“, und der Fall „ein Auftrag zum Löschen entzieht allein, der Benutzer bleibt bestehen
und aktiv“ hält ein Verhalten fest, das von Nr. 5 abweicht. Die Betreiber-Doku (`docs/user/betrieb-rechte-im-ziel.md`
§Was der Keycloak-Connector noch nicht führt, `docs/user/ziele-und-quellen.md` Abbildung und §Einem Programm Rechte in
Keycloak geben) nennt sie als Grenze; dieser Slice nimmt die Grenzen zurück.

**Teil A — Prüfung durch den Architect, Vorbedingung vor dem Code.** Der Port führt heute weniger Felder, als
`SPEC-450` Nr. 2 festlegt: `TargetObject` ohne `attributes`, `ObservedObject` ohne `attributes`, `serviceAccount`,
`connectorIdentity` und `administrativeRights`. Das ist eine Lücke des Codes gegen die Spezifikation, keine der
Spezifikation; der Architect liest trotzdem vor dem Code:

1. Welche Felder des Ports dieser Slice nachzieht und welche bei der Angleichung von `ProvisioningTarget` an `SPEC-450`
   bleiben (Zeile `wave-006-adapter` der Roadmap), und ob die Felder nach slice-660 im selben Modul liegen
   ([ADR-0120](../../adr/0120-provisionierung-als-optionale-blf-bibliothek.md)).
2. Welche Attribute der Abbildung Keycloak schreibt und vergleicht (Stammdaten nach Nr. 6, Benutzerattribute neben dem
   Kennzeichen der Anlage), und wie ein Attribut ohne Wert und ein mehrwertiges Attribut am Ziel gelesen werden.
   Dazu: ob das User Profile eines Realms ein Attribut so einstellen kann, dass der Connector es schreiben, aber nicht
   lesen darf. Dann liegt [slice-668](slice-668-entfernen-eines-beim-lesen-nicht-gezeigten-werts.md) in `done/`,
   bevor dieser Slice schließt.
3. Ob das Zurückhalten nach Nr. 8 g) allein das Framework aus `administrativeRights` des Vorab-Abgleichs trägt
   (`SPEC-450` Nr. 2 f)) oder ob `apply` es selbst prüft; und welcher Aufruf die effektiven Rollen des Service-Accounts
   liest, ohne den Selbsttest nach Nr. 9 zu wiederholen.

Findet der Architect eine Lücke der Spezifikation, schreibt er sie ohne ADR und Slice im Text, mit Zeile in der
Historie, und ein Spec-Review unter `docs/reviews/` liegt vor dem ersten Fall.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein `listAccounts` und kein `administrativeRights` an `TargetAccount` der Bestandsaufnahme — Träger
  [slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) (`listAccounts`); dieser Slice
  meldet die Verwaltungsrechte allein am `ObservedObject` des Vorab-Abgleichs.
- Keine Löschfrist und kein Löschauftrag aus dem Lebenszyklus der Identität — das Framework stellt heute aus `DELETED`
  ein `DISABLED` ohne Zuordnung (`DesiredStateRecorder`); den Übergang nach Ablauf der Löschfrist (`SPEC-225`) trägt
  [slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md). Dieser Slice baut den Ausgang
  des Connectors für einen Löschauftrag, den die Zielvorgabe trägt.
- Keine übrigen Vertragsfälle der Angleichung (`TGT-CT-09`, `-10`, `-13`, `-15`, die vollen Fälle von `TGT-CT-11` und
  `-14`) — sie bleiben in der Zeile `wave-006-adapter`; dieser Slice nimmt allein `TGT-CT-12` Fall 1 und 2 im
  Keycloak-Connector, weil sie das Schreiben eines Attributs prüfen.
- Kein E2E-Szenario `KC-E2E-009` — die `KC-E2E`-Szenarien schneidet
  [slice-463](slice-463-prozess-broker-tresor-und-keycloak-nachweise-zuschneiden.md) zu.
- Keine Änderung am Selbsttest nach Nr. 9 — gebaut mit slice-551; dieser Slice setzt seine Stellung voraus.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Attribute (Teil A Nr. 1 und 2, `SPEC-220` Nr. 6, `SPEC-450` Nr. 2 c)): Zustandsraum und Satztabelle der zitierten
      Stellen stehen in §3 vor dem ersten Fall. Zustandsraum aus dem Wortlaut: Attribut der Abbildung (in der Vorgabe
      mit Wert · ohne Wert · fehlt) gegen Ziel (gleich · verschieden · fehlt), Attribut außerhalb der Abbildung (bleibt
      unberührt, kein Vergleich), Ort (`readState` mit Differenz `ATTRIBUTE` · `apply` mit Anlage · mit Änderung),
      Service-Account (nie `ATTRIBUTE`, Nr. 8 d)); `TGT-CT-12` Fall 1 (Antwort 400 auf ein Stammdatum) und Fall 2
      (`emailVerified`) im Keycloak-Connector. Jeder neue Fall trägt das Tag seiner Stelle und wird unter einer je
      Fall benannten Mutation rot. Die Zellen zum Ausnehmungsschutz mit Feldern (§3) gehören dazu.
- [ ] Löschen und Verwaltungsrollen (`SPEC-220` Nr. 5, Nr. 8 e) und g)): Zustandsraum mit Sollzustand `DELETED`
      (mit · ohne `allowDelete`) gegen Konto (Benutzer · Service-Account · eigener Service-Account · nicht gefunden ·
      schon gelöscht), Wiederholung nach Zeitüberschreitung mit Zielwirkung; Zuordnung einer Rolle aus
      `realm-management` an einen Service-Account (`PRIVILEGE_EXCEEDED` vor dem Aufruf) gegen an einen Benutzer;
      effektive Rollen des Service-Accounts (leer · unmittelbar · aus Gruppe · aus zusammengesetzter Rolle) mit
      `administrativeRights` am `ObservedObject`. Der Fall „ein Auftrag zum Löschen entzieht allein …“ aus slice-551
      zieht nach Nr. 5 um; „Fall → Ziel“ nennt ihn. Ein Integrationsfall in
      `make integration-test-open-iam-connector-keycloak` belegt Löschen mit `allowDelete` und `administrativeRights`
      aus einer Gruppe an der Testinstanz. Jeder neue Fall wird unter einer je Fall benannten Mutation rot.
- [ ] Doku und Grenze: `docs/user/betrieb-rechte-im-ziel.md`, `docs/user/ziele-und-quellen.md` und das KDoc von
      `KeycloakTarget` nennen Attribute, Löschen und Nr. 8 g) als geführt; jede verbleibende Grenze ist gegen den Code
      gelesen, mit Ergebnis je Aussage in §3.
- [ ] **E2E-Szenarien:** `PROV-E2E-010`, `KC-E2E-011`, `KC-E2E-013`, `KC-E2E-014` sowie `LC-E2E-001` und
      `LC-E2E-003` (Löschen und Rückkehr am Ziel Keycloak) laufen vollständig in `make
      keycloak-e2e-embedded`. Jeder Teilfall des Wortlauts hat einen Fall mit roter Mutation; sein `@spec`-Tag nennt
      die Kennung. §3 führt je Teilfall eine Zelle, bevor der Slice nach `in-progress/` geht.
- [ ] `make gates` grün; `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)); `make spec-abdeckung` ohne Befund, die
      Matrix mit Commit; ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure die
      bestehenden E2E-Targets nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b).
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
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
| `spec/specification.md` (`SPEC-220` Nr. 5, 6, 8 g), Historie) | update, falls Teil A eine Lücke findet | Teil A Nr. 2 und 3 |
| `iam/ports/open-iam-api/src/main/` (`Provisioning.kt`: `TargetObject`, `ObservedObject`) | update | Felder nach `SPEC-450` Nr. 2, soweit Teil A Nr. 1 sie diesem Slice zuweist; Signaturstand nach [ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md) mit `make port-signaturen-schreiben` |
| `iam/application/open-iam-provisioning/src/main/` (Bildung der Zielvorgabe, Zurückhalten nach `SPEC-450` Nr. 2 f)) | update | Attribute aus Sollzustand und Abbildung (`SPEC-408` Nr. 7 d) (2)); Vorgabe ohne neue Zuordnungen und ohne Aktivieren bei `administrativeRights` |
| `iam/testing/open-iam-testing/` (`ProvisioningTargetContract`, Double) | update | Vertragsfälle zu den neuen Feldern, `TGT-CT-12` Fall 1 und 2 |
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/main/` (`KeycloakTarget`, KDoc) | update | Attribute schreiben und vergleichen, Löschen, Nr. 8 e) und g); Grenze im KDoc entfällt für diese Teile |
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/test/` | neu / update | Fälle je Zelle nach [LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel); Lösch-Fall aus `KeycloakTargetSelbsttestTest` zieht um |
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/integration/` (Fall, Realm-Datei) | update | Löschen mit `allowDelete`, Verwaltungsrechte aus einer Gruppe |
| `harness/README.md` (Zeile der Integrationseinheit), `harness/sensors/integration-test.md` | update | neue Fälle der Einheit (`AGENTS.md` §4) |
| `docs/user/betrieb-rechte-im-ziel.md`, `docs/user/ziele-und-quellen.md` | update | Grenzen zurücknehmen, Fehlerbilder `MAPPING_VIOLATION` und `PRIVILEGE_EXCEEDED` |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix nach `make spec-abdeckung`; Stempel aus den Läufen (`AGENTS.md` §3.8) |

**Fall → Ziel:** „ein Auftrag zum Löschen entzieht allein, der Benutzer bleibt bestehen und aktiv“
(`KeycloakTargetSelbsttestTest`) → Fall zu Nr. 5 mit `allowDelete` und ohne; Rest: keiner.

**Zellen des Ausnehmungsschutzes mit Feldern**, aus slice-315 übernommen (Code-Review Teil B, F-4). Voraussetzung ist,
dass [slice-315](../done/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md) in `done/` liegt; er bringt
den Ausnehmungsschutz und die zugehörige Spezifikation nach `main`. Die Kennungen A-n sind die seiner Tabelle in §3.
„Nicht vergleichbar“, „Wert-Treffer“ und „fremde Ausnehmung“ haben die dortige Bedeutung. Sie laufen in
`AusnehmungsschutzTest` gegen eine Zielvorgabe mit Feldern; das Konto ist verwaltet. Ein freigeschaltetes Feld in der
Vorgabe setzt voraus, dass Teil A es diesem Slice zuweist; weist er es der Angleichung in `wave-006-adapter` zu, nennt
der Planner dort einen Träger, bevor dieser Slice startet.

| Zelle | Aufbau | Erwartung | Rote Mutation |
|---|---|---|---|
| A-1, Feld | Ausnehmung nicht vergleichbar; Auftrag allein mit Entfernen eines freigeschalteten Werts | Wert im Ziel entfernt, `VERIFIED` | Entfernen eines Werts nicht als Entzug behandelt |
| A-5, Feld | Ausnehmung mit der Kennung des Kontos, je ohne Vergleichskennung und mit gleichem Abgleichswert; derselbe Auftrag | kein schreibender Aufruf, `SCOPE_VIOLATION` | Treffer der Kennung als Wert-Treffer behandelt |
| A-7, Feld | Wert-Treffer; derselbe Auftrag | Wert im Ziel entfernt, `VERIFIED`; das ausgenommene Konto unverändert | Wert-Treffer hält Entzüge auf |
| A-2 und A-9, Attribut | nicht vergleichbar bzw. Wert-Treffer; Auftrag mit Entzug und geändertem Attribut in der Vorgabe | Entzug wirksam, Attribut nicht geschrieben, danach `QUARANTINED` mit `OPERATION_UNSUPPORTED` bzw. `SCOPE_VIOLATION` | volle Zielvorgabe übergeben |
| A-5, A-8 und A-18, Attribut | Treffer der Kennung, Abgleichswert nicht bestimmbar bzw. `matchKey` nicht verfügbar; Auftrag allein mit geändertem Attribut in der Vorgabe | kein schreibender Aufruf; Code wie in slice-315 je Zelle | Attribut der Vorgabe an der Prüfung vorbei geschrieben |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `wave-006-adapter` ist eröffnet;
[slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) und slice-551 liegen in `done/`
(dieser Slice ändert `open-iam-provisioning` und `KeycloakTarget.kt`). slice-315 liegt in `done/`. `LC-E2E-001` und
`LC-E2E-003` brauchen zusätzlich slice-623 in `done/`. Teil B startet
erst, wenn die Antworten aus Teil A und, falls die Spezifikation geändert ist, das Spec-Review dazu auf `main` liegen.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Teil A weist diesem Slice Felder des Ports zu, die mehr als `attributes` und
  `administrativeRights` umfassen; dann teilt der Planner in Attribute (Liefer-Punkt 1) und Löschen mit
  Verwaltungsrollen (Liefer-Punkt 2).
- `in-progress` → `open` (blockiert): Teil A findet, dass das Zurückhalten nach Nr. 8 g) eine Festlegung im Lastenheft
  braucht, die [LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) f) nicht trägt;
  dann entscheidet der Operator über einen Change Request.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, und die Closure-Notiz verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Das Löschen ändert das Verhalten, das `make keycloak-e2e-embedded` fährt, falls die Referenzanwendung eine Abbildung
  mit `allowDelete` führt; ein Auslöser nach `SPEC-542` Anm. 10 Nr. 7 entsteht erst mit einer Datei unter
  `referenzanwendung/` — **Ausgang:** bei Closure.
- Felder des Ports, die slice-660 verschiebt, kollidieren mit den Feldern dieses Slice — **Ausgang:** bei Closure.
- `TargetTestBase` beantwortet die Suche `/clients?clientId=realm-management&first=0&max=100` still mit der
  Pflichteinrichtung, weil sie zugleich Aufruf (1) des Selbsttests ist; ein Fall zu Nr. 8 g), der den Client
  `realm-management` der Positivliste sucht, sähe diese Suche nicht in `calls` (slice-551, Code-Review F-5) —
  **Ausgang:** bei Closure.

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

Offen bis zur Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`).

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-18 gesichtet. Treffer:
`BEO-ALL/benannt-statt-gebaut-ohne-traeger` — der Anlass dieses Slice;
`BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus` — der Port führt Felder von `SPEC-450` Nr. 2 nicht;
`BEO-ALL/rot-bedingung-eines-falls-nicht-benannt` — Mutation je Fall vor dem Review benennen.

Alle berührten Sub-Areas GF.
