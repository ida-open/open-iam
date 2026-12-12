# Slice slice-388: Keycloak-Connector auf die Integrationsstufe umstellen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-012-teststufen](../wave-012-teststufen.md).

**Bezug:** [LH-QA-20](../../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität) ·
[LH-QA-24](../../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e) ·
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) ·
[LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) (Nr. 1 b), §Übergang Schritt 6) ·
[ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md).

**Berührte Spec-Stellen:** `SPEC-542` Anm. 10 Nr. 9 (Liste der umgestellten Adapter) · `SPEC-450` Nr. 5 und Nr. 10.

**Verantwortlich:** Claude (Zweig `slice-388`).

**Autor:** Claude (Planner). **Datum:** 2026-12-11.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `open-iam-connector-keycloak` ist umgestellt: Seine Vertragsfälle und die Systemfälle, die `slice-383` ihm als
Integration zuordnet (Rechtegrenze, Fehlerantworten, abgewiesener Realm `master`), laufen in seinem
Integrations-Quellsatz gegen Keycloak allein, ohne PostgreSQL und ohne Komposition, mit gültigem Stempel; der Connector
steht in der Liste der Spezifikation ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md)).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Integrations-E2E nach
  [LH-QA-24](../../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e) — sie bleiben Szenarien
  der Stufe E2E je Komposition (Nr. 1 c) der ADR) und ziehen mit `slice-389` um; ob ein Pflichtfall künftig allein in
  der Integration läuft, entscheidet der Change Request zum Lastenheft, nicht dieser Slice.
- Keine weiteren Connectoren — sie sind nicht gebaut (`wave-006-adapter`) und bekommen ihre Integration mit dem Slice,
  der sie baut (Nr. 7 der ADR).
- Keine Änderung am Hauptcode des Connectors — ein Befund bekommt einen Träger in `open/`.

**Plan-Änderung (Entscheidung des Menschen, 2026-12-11):** Zwei Vertragsfälle setzen eine Fähigkeit voraus, die Keycloak
nicht hat. `TGT-CT-01` verlangt zwei Treffer zu einem Abgleichswert, Keycloak führt Benutzernamen aber eindeutig.
`TGT-CT-14` verlangt im sechsten Fall den `reasonCode`, den die Fixture vorgibt; ein echtes Ziel bildet ihn selbst. Der
Connector ist in beiden Fällen richtig. Der Slice ergänzt deshalb das Testkit um zwei Fähigkeitskennzeichen am
`ProvisioningTargetSubject` (`uniqueMatchKey`, `targetDerivedReasonCode`) und zieht `SPEC-450` Nr. 5 und Nr. 10 mit je
einem Satz nach. Der Fake setzt keines der Kennzeichen; seine Fälle, seine Menge und sein Bericht in
`make contract-test` bleiben gleich. Zeigt der Bau eine weitere Abweichung, bei der der Connector richtig ist, bekommt
der Vertrag ebenso ein Kennzeichen. Ist der Connector falsch, hält der Lauf an und meldet den Fehler.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Vertragsfälle: Hat das Testkit Vertragsfälle für den Port des Connectors, fährt der Integrations-Quellsatz sie
      gegen Keycloak, mit derselben Menge wie der Fake-Lauf im Bericht von `make contract-test`; hat es keine, nennt §7
      das als Lücke mit Träger.
- [x] Systemfälle: Jeder Fall, den `slice-383` dem Connector als Integration zuordnet, liegt im Integrations-Quellsatz
      und nicht mehr im Quellsatz `durchstich`; §3 nennt je Fall Quelle, Ziel und die Zusicherungen, die er behält.
- [x] Umgestellt: Die Einheit hat einen gültigen Stempel und eine eigene Compose-Datei mit Keycloak allein, Image per
      Digest; der Connector steht in der Liste der Spezifikation mit Zeile in der Historie.
- [x] `make gates` grün. Die Closure fährt die Läufe nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md)
      §Übergang für „jeden anderen Slice mit Code“: die drei Durchstich-Targets nach
      [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) und das Aggregat der
      Integration für die Einheiten, die es dann gibt (Nr. 4 a)), Beleg Exit 0 mit Commit; Dauer je Target in §7.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/` (Integrations-Quellsatz, Compose-Datei der Einheit, Build-Datei) | neu, update | Fälle gegen Keycloak allein |
| `referenzanwendung/src/durchstich/` (Fälle des Connectors) | update, entfernt | Umzug ohne Doppelung |
| `iam/testing/open-iam-testing/` (`ProvisioningTargetContract`, Fälle der Kennzeichen) | update, neu | Fähigkeiten des Ziels im Vertrag |
| Konfiguration von a-check (`shapes`) | update | Allowlist der Projektkanten |
| `spec/specification.md` (`SPEC-450` Nr. 5 und Nr. 10, Liste, Historie) | update | Kennzeichen, Eintrag des Connectors |
| `repo.mk`, `harness/README.md` §Sensors, `harness/sensors/integration-test.md` | update | Target der Einheit |
| `stempel/` | update | Stempel der Läufe |

- Kandidaten nach Namen beim Planen: `KeycloakDurchstichTest` und `BetreibergebundenesKeycloakZielTest`; was davon
  Integration und was E2E ist, sagt die Inventur. Fälle über Rolle, Entzug und Audit im ganzen Weg bleiben E2E.
- Die Realm-Konfiguration der Testinstanz übernimmt die Einheit aus `referenzanwendung/compose-keycloak.yaml`, ohne
  PostgreSQL.
- Mutationsproben je Systemfall wie in `slice-387`.

### Plan des Laufs (Implementer, 2026-12-11)

**Stufe je Fall** (Nr. 1 der [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md)): Aus dem Quellsatz
`durchstich` zieht allein der Fall „der Service-Account trägt aus realm-management allein die Rollen der
Pflichteinrichtung“ von `KeycloakDurchstichTest` um (`slice-383` §3: `I K 1`). Er ist Integration und kommt in den
Quellsatz `integration` des Connectors. Die übrigen zwölf Fälle der Klasse und `BetreibergebundenesKeycloakZielTest`
bleiben im Durchstich: Sie sind E2E bzw. `U ref`. Neu und von der Stufe Integration sind die Vertragsfälle
`TGT-CT-01` bis `-06`, `-11`, `-12` und `-14` gegen Keycloak und drei Fehlerantworten: eine Zuordnung außerhalb der
Rechte des Service-Accounts, ein falsches Client-Geheimnis und eine Gruppe, die das Ziel nicht führt. Dazu kommt der
abgewiesene Realm `master` (auch `Master`); der Fall belegt, dass dabei keine Anfrage das Ziel erreicht. Die
Kennzeichen im Testkit prüft der Test-Task von `open-iam-testing` als Unit.

**Bau:**

- Testkit (`open-iam-testing`, `ProvisioningTargetContract`): Mit `uniqueMatchKey` legt `TGT-CT-01` das zweite Objekt
  mit anderem Abgleichswert an und verlangt genau einen Treffer ohne `failure`. Mit `targetDerivedReasonCode` vergleicht
  der sechste Fall von `TGT-CT-14` Art, Name und `grant` jeder Abweisung und verlangt einen nicht leeren `reasonCode`.
  Ohne Kennzeichen gilt beides wie bisher.
- Connector: Build-Datei mit `openiam.integration` und `integrationImplementation(project(":open-iam-testing"))`.
  `src/integration/compose.yaml` startet Keycloak allein, mit demselben Image und Digest wie die Referenzanwendung.
  Keycloak spricht HTTP auf `127.0.0.1`; TLS endet am Proxy des Tests, und der Connector spricht allein mit ihm. Die
  beiden Client-Geheimnisse entstehen je Lauf. Sie kommen nach `up --no-start` per `docker compose cp` in den Dienst,
  das Entrypoint-Skript reicht sie an den Import weiter (Nr. 3 c)). `src/integration/realm-openiam-ziel.json` ist die
  Pflichteinrichtung der Referenzanwendung. Dazu kommen die Gruppen der Vertragsfälle und ein Client der Fixture mit
  `realm-admin`, der die Ausgangszustände anlegt und liest. `src/integration/ports` nennt `provisioning-target`.
- Fixture: `TargetFixture` über einen HTTPS-Proxy im Test. Er leitet jede Anfrage an Keycloak weiter, schreibt die
  schreibenden Aufrufe als `TargetWrite` mit und spielt die Störungen des Vertrags ein: Lesen mit 503, Schreiben mit
  429 (vorübergehend), 400 (dauerhaft) oder 500 (unbekannter Ausgang), Entzug mit 403, verlorene Antwort einer Anlage
  mit 502 nach der Weiterleitung. Die Ausgangszustände legt `partialImport` an, mit der Kennung aus dem Fall.
- Durchstich: Der umgezogene Fall und seine Hilfsfunktion verlassen `KeycloakDurchstichTest`.
- `SPEC-450` Nr. 5 und Nr. 10, `SPEC-542` Anm. 10 Nr. 9 (Zeile „Umgestellte Adapter“), Historie. a-check: Zeile des
  Connectors unter `shapes`. `repo.mk`: `make integration-test-open-iam-connector-keycloak`. `harness/README.md`
  §Sensors und `harness/sensors/integration-test.md`. Stempel aus `make gates` und `make integration-test`.

**Matrix der Zusagen** — je Zelle Erwartung, Stelle und Beleg:

| Zusage | Erwartung | Stelle | Beleg |
|---|---|---|---|
| Vertragsfälle gegen Keycloak | dieselbe Menge der `ruleId` wie der Fake-Lauf, Status `PASS` | `SPEC-542` Anm. 10 Nr. 2 | `make integration-test`; Mutation: Fall aus dem Lauf entfernt |
| `uniqueMatchKey` | ein Treffer ohne `failure`; zwei Treffer oder `failure` sind rot | `SPEC-450` Nr. 5, Nr. 10 | Unit in `open-iam-testing`: gestellter Fake mit zwei Treffern rot |
| `targetDerivedReasonCode` | leerer `reasonCode` oder falscher `grant` rot | `SPEC-450` Nr. 10 | Unit in `open-iam-testing`: gestellter Fake rot |
| Fake ohne Kennzeichen | Fälle und Bericht unverändert | `SPEC-542` Anm. 10 Nr. 2 | `make contract-test` |
| Rechtegrenze | die Rollen der Pflichteinrichtung, nicht mehr | `SPEC-212` | Mutation: Rolle im Realm ergänzt |
| Rechte im Realm der Referenzanwendung | Rollen und Gruppen des Service-Accounts wie in der Kopie des Connectors | `SPEC-212` | `make test` (`RealmRechteKopplungTest`); Mutation: `view-clients` in der Datei der Referenzanwendung |
| Zuordnung außerhalb der Rechte | `FAILED` mit `INSUFFICIENT_RIGHTS`, Benutzer unverändert | `SPEC-135` | Mutation: Gruppe in die Rechte aufgenommen |
| falsches Geheimnis | `CREDENTIALS_INVALID` | `SPEC-135` | Mutation: Abbildung 401 im Connector |
| Gruppe fehlt im Ziel | `TARGET_DEFINITION_MISSING` | `SPEC-135` | Mutation: Abbildung 404 im Connector |
| Realm `master` | `MAPPING_VIOLATION`, keine Anfrage | `SPEC-220` | Mutation: Vergleich auf `master` entfernt |

**Gesehene Rotläufe** (Wegwerfkopie des Stands mit dem Code): `uniqueMatchKey`-Orakel auf `true` färbt die zwei
Fälle mit zwei Objekten im Ziel rot; `ownReasonCodes` ohne Ersetzung färbt die Fälle mit Kennzeichen rot. In einem
Lauf gegen Keycloak färben `view-clients` am Service-Account, `g-foreign` in den Rechten, 404 auf `OPERATION_REJECTED`
und der entfernte Vergleich auf `master` je ihren Fall rot, die Vertragsfälle bleiben grün. Nicht gesehen: die
Abbildung 401 und ein aus dem Lauf entfernter Vertragsfall; den Vergleich der `ruleId` belegt `make stempel-probe`.
`manage-users` am Service-Account taugt nicht als Probe: Keycloak entzieht dann der Fixture den Zugriff auf Benutzer
und Gruppen, der Lauf bricht vor den Fällen ab.

**Nach dem Review (F-1):** Die Integrationseinheit lädt die Realm-Datei der Referenzanwendung nicht direkt, weil
Keycloak je Realm eine Datei einliest und die Einheit Gruppen, Rechte und den Client `openiam-fixture` dazu braucht. Den
Gegenstand des umgezogenen Falls hält deshalb ein Kopplungsfall in `make test`: Er liegt in der Referenzanwendung,
deren Einheit beide Dateien im Eingang hat, und vergleicht Rollen und Gruppen des Service-Accounts. Rot gesehen:
`view-clients` und eine Gruppe `/berichte` am Service-Account in der Datei der Referenzanwendung.

**Durchstiche:** Sie laufen an der Closure. Der Lauf belegt `make test`, `make integration-test`, die Mutationen und
`make gates`.

**Gelesen wurden:** `SPEC-135` (Klassen der Antworten), `SPEC-170` (Linie und Digest des Images), `SPEC-212`
(Pflichteinrichtung), `SPEC-220` (Realm `master`), `SPEC-299` Nr. 2 d) (Mittel der Fixture).

**Benannt statt gebaut:** TLS von Keycloak selbst prüft die Einheit nicht, das tut der Durchstich. Rückruf und
Namensprüfung belegen die Unit-Fälle gegen den lokalen Server. Die Integrations-E2E nach
[LH-QA-24](../../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e) bleiben bei `slice-389`.
Kriterien der `LH-*` im Bezug:
[LH-QA-20](../../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität) Negative „ein
fehlender, nicht ausgeführter Contract-Test“ hält der Vergleich der Vertragsfälle.
[LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) Negative (Realm `master`,
Rechtegrenze) halten die Systemfälle oben. Alles Übrige halten weiter Unit-Fälle und Durchstich.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-384` und `slice-383` liegen in `done/`; kein Slice, der
`open-iam-connector-keycloak` ändert, liegt in `in-progress/`. Läuft neben `slice-386` und `slice-387`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Fälle passen nicht in einen Lauf; dann teilt der Planner
  Vertrags- und Systemfälle.
- `in-progress` → `open` (blockiert): Ein Fall braucht für seine Zusicherung die Persistenz oder den Core (etwa den
  Auftrag im Ergebnis-Audit); dann ist er E2E, und die Inventur wird berichtigt, bevor der Slice weitergeht.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, das Aggregat endet mit Exit 0 und gültigen Stempeln, und die
Closure-Notiz verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Keycloak startet langsam; die Einheit dauert dann länger als ihr Anteil am Durchstich, und der Gewinn an der
  Slice-Closure entsteht nur über den Stempel.
- Das Testkit führt keine Vertragsfälle für den Connector-Port; dann prüft die Integration allein Systemfälle, und Fake
  und Connector sind nicht an dasselbe Verhalten gebunden.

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

Die Closure-Notiz entsteht aus den Lauf-, Review- und Verifikationsbelegen.

- **Was hat funktioniert:** Der Rahmen der Integrationsstufe trug den Connector ohne Umbau; die Vertragsfälle laufen
  gegen Keycloak allein mit derselben Menge wie der Fake-Lauf, die Systemfälle (Rechtegrenze, Fehlerantworten, Realm
  `master`) liegen im Integrations-Quellsatz.
- **Was ging anders als geplant:** Zwei Vertragsfälle setzen Fähigkeiten voraus, die Keycloak nicht hat; das Testkit
  bekam die Kennzeichen `uniqueMatchKey` und `targetDerivedReasonCode` (Plan-Änderung in §1, `SPEC-450` Nr. 5 und
  Nr. 10).
- **Doku-Update:** `SPEC-450` Nr. 5 und Nr. 10, `SPEC-542` Anm. 10 Nr. 9 (Zeile „Umgestellte Adapter“) mit Historie;
  `harness/README.md` §Sensors und
  [`harness/sensors/integration-test.md`](../../../../harness/sensors/integration-test.md).
- **Review:** [Report vom 2026-12-12](../../../reviews/2026-12-12-slice-388-review.md) — F-1 MEDIUM behoben, belegt
  durch den Kopplungsfall `RealmRechteKopplungTest` in `make test` (§3 „Nach dem Review“, rot gesehen); F-2 und F-3
  INFO, F-3 durch den Merge von `main` erledigt.
- **Verifikation:** [Bericht vom 2026-12-12](../../../reviews/2026-12-12-slice-388-verifikation.md) — bestanden;
  V-1 und V-2 INFO. **V-1 hingenommen:** Den Kopplungsfall nennt der Sensor-Beleg; die Zeile von `make test` in
  `harness/README.md` bleibt ohne ihn. V-2 steht unten als Restrisiko.
- **Belege mit Commit:** Auf `83c1103f6`, der `main` (`15cd2caa5`) enthält (Merge „Bereits aktuell“), lief
  `make gates` (Exit 0, 133 s, ohne neue Stempel); danach nacheinander nach
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) und
  [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) §Übergang `make durchstich` (Exit 0, 422 Fälle,
  791 s), `make durchstich-keycloak` (Exit 0, 12 Fälle, 91 s), `make durchstich-ganzer-weg` (Exit 0, 1 Fall, 73 s),
  `make contract-test` (Exit 0, 556 Fälle `PASS`, 23 s) und `make integration-test` (Exit 0, 5 Einheiten `PASS`,
  darunter `integration-open-iam-connector-keycloak-jdk21`, `ddl-blf-archive-postgresql` per Stichprobe, 4 s), je
  ohne Fehlschlag. `make stempel-check` danach grün, keine Einheit ohne gültigen Stempel; kein Stempel geändert. Danach
  ändern die Commits des Zweigs allein `docs/`.
- **Risiken aus §6:** „Keycloak startet langsam“ **entfallen** — die Einheit läuft nur ohne gültigen Stempel, an
  dieser Closure wurde sie übernommen (4 s); „keine Vertragsfälle für den Connector-Port“ **entfallen** — `TGT-CT-*`
  laufen gegen Keycloak.
- **Restrisiko (V-2):** `RealmRechteKopplungTest` vergleicht die direkten Zuordnungen des Service-Accounts; eine
  zusammengesetzte Realm-Rolle oder `defaultRole` allein in der Datei der Referenzanwendung bliebe unbemerkt. Beide
  Dateien führen derzeit keine.
- **Lerneintrag (geschärfte Regel):** Zieht ein Fall um, zieht die Datei mit, die er prüft: Im Durchstich prüfte der
  Rechtefall die Realm-Datei der Referenzanwendung, in der Integration nur ihre Kopie (F-1). Der Plan eines Umzugs nennt
  je Fall außer Quelle und Ziel auch den geprüften Gegenstand und wer ihn danach hält.
- **Beobachtungs-Register:** F-1 als Vorgang zu `BEO-ALL/abdeckung-beim-umzug-der-tests-verloren` (jetzt 2×,
  [Evidence](../observations/BEO-ALL/abdeckung-beim-umzug-der-tests-verloren/evidence/slice-388.md)).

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`, Kürzel `ALL`); der Slice berührt Testquellen,
Build-Konvention, Skripte und Dokumente dieser einen Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-11 durchgegangen. Treffer:
`BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus` (offen, 8×; Ausgang steht aus) — der Vergleich der Vertragsfälle
zählt eine solche Lücke dort; `BEO-ALL/abdeckung-beim-umzug-der-tests-verloren` (offen, 1×); verkörpert und zu beachten:
`BEO-ALL/flackernder-fall-unter-last`.

Alle berührten Sub-Areas GF.
