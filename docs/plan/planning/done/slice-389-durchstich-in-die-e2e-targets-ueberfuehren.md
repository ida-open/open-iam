# Slice slice-389: Durchstich in die E2E-Targets überführen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-012-teststufen](../wave-012-teststufen.md).

**Bezug:** [LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) ·
[LH-FA-22](../../../../spec/lastenheft.md#lh-fa-22--end-to-end-tests-für-die-kompositionen-des-nachweises) ·
[LH-QA-22](../../../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen) ·
[LH-QA-24](../../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e) ·
[LH-QA-34](../../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung) ·
[LH-QA-40](../../../../spec/lastenheft.md#lh-qa-40--nachweis-der-autorisierung) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) (Nr. 1 c), Nr. 4, Nr. 6, §Übergang Schritt 7) ·
[ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) ·
[ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md).

**Berührte Spec-Stellen:** Eintrag der Teststufen aus `slice-382` · `SPEC-088` · `SPEC-117` · `SPEC-540`.

**Verantwortlich:** Claude (Zweig `slice-389`).

**Autor:** Claude (Planner). **Datum:** 2026-12-11.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der Quellsatz `durchstich` enthält allein Fälle der Stufe E2E, sie laufen hinter E2E-Targets, die damit
bestehen (`SPEC-542` Anm. 10 Nr. 1): `make e2e-embedded` und `make keycloak-e2e-embedded` für die Fälle der
Keycloak-Integrations-E2E. Die Durchstich-Targets gehen in ihnen auf, und die Träger folgen der vollständigen
Umstellung. Seine Closure ist die
vollständige Umstellung nach §Übergang von [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Bericht nach `SPEC-089` und keine Abdeckungsmatrix — `slice-390`.
- Keine weitere Komposition, kein `make e2e-distributed` und kein `make e2e-conformance` — gebaut ist allein die
  Basiskomposition; beides trägt `wave-007-kompositionen`.
- Keine neuen Szenarien — der Slice überführt den Bestand; fehlende Szenarien der Matrix nennt `slice-390` mit Träger.
- Kein E2E-Target ohne Fall dahinter, auch nicht als Platzhalter mit Exit 2 (`make security-negative-test`,
  `make oidc-security-check`, `make embedded-smoke`, `make conformance-check`, die übrigen `<Bereich>`-Targets) — jedes
  kommt mit seinem ersten Fall (`SPEC-542` Anm. 10 Nr. 1, Ergebnis zu R-8 in §4).
- Kein Release-Gate — `wave-008-release`; Nr. 4 d) der ADR steht in der Spezifikation.
- Kein Smoke-Subset an jeder Closure — Alternative F der ADR ist verworfen, ihr Trigger steht in der ADR.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] E2E-Targets: Jeder Fall, den `slice-383` als E2E führt, läuft hinter einem E2E-Target der Spezifikation; jede
      Klasse der Inventur mit anderer Stufe hat ihren Quellsatz verlassen (Abgleich in §7); die Durchstich-Targets und
      ihre Skripte sind entfernt oder gehen in den E2E-Targets auf, und kein Dokument außerhalb von `docs/plan/` und der
      Historie nennt sie noch als Pflicht.
      „d migrate erhaelt alte Auftraege …“ ist E2E trotz `I P` in `slice-383`, bleibt deshalb im Quellsatz `durchstich`.
      Beleg: §7 „Abgleich mit der Inventur“ und „V-1“.
- [x] Träger der vollständigen Umstellung: `.claude/commands/close-welle.md` Schritt 1 nach Nr. 4 c),
      `.claude/commands/implement-slice.md` und `.claude/agents/verifier.md` nach Nr. 4 a) und b) ohne Übergangsregel,
      je mit den bestehenden E2E-Targets nach `SPEC-542` Anm. 10 Nr. 1 statt einer festen Liste,
      `harness/README.md` §Sensors und die Sensor-Beschreibungen auf die E2E-Targets, `make durchstich-abdeckung` mit
      dem Gegenstand nach Nr. 6 (Integrationseinheiten und E2E-Targets). Beleg: Verifikation DoD Nr. 2, V-AB.
- [x] Beleg: Alle E2E-Targets enden auf dem Closure-Stand mit Exit 0, das Aggregat mit gültigen Stempeln; §7 nennt die
      Dauer der E2E-Targets zusammen und die des Aggregats mit lauter ungültigen Stempeln (Trigger der ADR). Beleg: §7
      „Belege mit Commit“.
- [x] Befund R-8 aus `docs/reviews/2026-12-11-slice-382-review-r3.md` nach dem Ergebnis in §4: Auf dem Closure-Stand
      nennt `make help` `make e2e-embedded` und `make keycloak-e2e-embedded`, jeder Fall des Quellsatzes `durchstich`
      läuft hinter einem davon, kein anderes E2E-Target der Tabelle in `SPEC-542` Anm. 10 Nr. 1 steht ohne Fall in
      `make help`, und der Diff schreibt die Zeile „Vollständige Umstellung“ auf `erfolgt` (Nr. 9). Beleg:
      Verifikation §Vollständige Umstellung.
- [x] `make gates` grün. Die Closure fährt die Läufe nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md)
      §Übergang für „jeden anderen Slice mit Code“: die drei Durchstich-Targets nach
      [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) und das Aggregat der
      Integration für die Einheiten, die es dann gibt (Nr. 4 a)), Beleg Exit 0 mit Commit; Dauer je Target in §7. Statt
      der Durchstich-Targets, die dieser Slice ablöst, fahren die E2E-Targets auf dem Closure-Stand. Beleg: §7 „Belege
      mit Commit“.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8). Beleg: §7 „Review“.
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags. Beleg: §7 „Doku-Update“.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag. Beleg: §7 „Lerneintrag“.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen). Beleg: §7 „Risiken aus §6“.
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `referenzanwendung/` (Build-Datei, Compose-Dateien, Meldung in `DerivedSchemaProbe.kt`) | update | Kommentare, Beschreibungen der Test-Tasks und der Einstieg der Meldung auf die E2E-Targets; die Fälle bleiben, wie sie sind |
| `tools/repo/durchstich.sh`, `tools/repo/durchstich-keycloak.sh`, `tools/repo/gradle.sh` | update | Skripte der E2E-Targets, Namen bleiben (Auslöser nach `SPEC-542` Anm. 10 Nr. 7); Meldungen und Kopf nennen die E2E-Targets |
| `tools/repo/durchstich-abdeckung.sh`, `build-logic/src/main/kotlin/openiam.stempel.gradle.kts` | update | Messlauf nach Nr. 6 der ADR: Integrationseinheiten und E2E-Targets; der Agent misst auch `integrationTest`; `make durchstich-abdeckung` läuft nach `make contract-test`, dessen Bericht die Integrationseinheit vergleicht |
| `repo.mk` | update | `make e2e-embedded`, `make keycloak-e2e-embedded`; die drei Durchstich-Targets entfallen |
| `.claude/commands/close-welle.md`, `.claude/commands/implement-slice.md`, `.claude/agents/verifier.md`, `.claude/agents/planner.md` | update | Pflichtläufe nach Nr. 4 ohne Übergang; `planner.md` trägt dieselben Übergangsregeln |
| `harness/README.md` §Sensors, `harness/sensors/durchstich.md`, `harness/sensors/durchstich-abdeckung.md`, `harness/sensors/coverage-check.md`, `harness/sensors/integration-test.md` | update | Zeilen und Sensor-Beschreibungen der E2E-Targets und des Messlaufs; `durchstich.md` behält den Namen, weil abgeschlossene Pläne, Belege und Register ihn als Pfad nennen |
| `README.md`, `README.de.md`, `docs/developer/bauen-und-testen.md` | update | Anleitungen nennen die E2E-Targets; `docs/referenzanwendung/` nennt allein `tools/repo/durchstich-schema.sh`, dessen Name bleibt |
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/` (KDoc in `KeycloakTarget.kt`) | update | KDoc nennt `make keycloak-e2e-embedded` statt der entfallenen Targets |
| `spec/specification.md` | update | `SPEC-542` Anm. 10 Nr. 1, 5, 7, 9, 11 und die Zeile „Vollständige Umstellung“; `SPEC-540` Anm. 9 (Gegenstand nach Nr. 6); `SPEC-513` Anm. 6 Satz 1; `SPEC-054`, `SPEC-088` ohne Übergang; Historie |
| Pläne in `docs/plan/planning/open/`, `wave-004-kern.md`, `roadmap.md`, `CO-002` | update | reiner Text: die entfallenen Target-Namen werden die E2E-Targets |

- Ob der Quellsatz umbenannt wird, folgt aus dem Eintrag der Teststufen (`slice-382`); der Plan legt keinen Namen fest.
- Die Szenario-Kennungen nach `SPEC-083` bekommen die Fälle hier nur, soweit der Target-Vertrag sie verlangt; die
  Zuordnung zu Anforderungen trägt `slice-390`.
- Abgleich mit der Inventur: Jede Zeile der Tabelle aus `slice-383` hat ihren Ausgang (verlagert mit Slice, E2E hier).
- Übernommen aus `slice-385` (umgestuft von Unit `blf-policy`, die Zusicherung braucht PostgreSQL und Core zugleich):
  `TenantModelPostgresTest` „kalter Modellkatalog verwendet nach verzögerter Metadatenabfrage nur seine Restfrist“,
  `TenantPolicyGraphDurchstichTest` „nicht lesbare Relation liefert einen Fehler statt fachlicher Abwesenheit“.
- Übernommen aus `slice-394` (umgestuft von Unit `open-iam-identity`, der Fall beobachtet über Engine und Komposition
  die Wartekante einer zweiten Transaktion in PostgreSQL): `PrincipalIdentityDurchstichTest` „gewöhnliche Relation
  wartet auf Revision und legt den Ruheeintrag im Commit ab“.
- Übernommen aus `slice-403` (Unit-Fall dort in `blf-testing`; im Durchstich verbleibt die Verdrahtung in
  `Basiskomposition`, die kein anderer Fall hält, nach dem Ergebnis zu R-6 a) in §4 von `slice-395` E2E):

  | Fall | Verdrahtung |
  |---|---|
  | `RecalculationCatchupDurchstichTest` „Nachholen bindet abgelaufene und entfernte Änderungen in begrenzten Gruppen“ | Frist aus `eventRetentionDays` an `RecalculationCatchup` (`recalculationCatchup` der Komposition) |
  | `RecalculationCatchupDurchstichTest` „gesperrter Mandant ruht und ein fälliger Rest wird angezeigt“ | Gruppengröße aus `eventCausesCleanupBatchSize` an `RecalculationCatchup` |
  | `ProzessTest` „der Prozessport zeigt nur freigegebene Objektkennungen und bindet seinen Cursor an die Filter“ | `processQueries` mit dem Autorisierungsschritt der Komposition schreibt beim Lesen und bei Abweisungen kein Audit (`SPEC-491` Nr. 3); Rechte aus den Grants der Komposition |

- Übernommen aus `slice-395` (Stufe E2E nach dem Ergebnis zu R-6 in §4 dort: Verdrahtung einer Komposition, die kein
  anderer Fall hält, oder Logik eines IAM-Moduls neben einem weiteren Modul mit Ports, für die das Testkit
  Vertragsfälle führt). Die zwei Fälle aus `TenantModelPostgresTest` haben zugleich einen Unit-Fall gleichen Namens
  in `ModellKatalogTest` (`blf-testing`):

  | Fall | gebunden |
  |---|---|
  | `ProzessRechtePostgresTest` „die Verarbeitung weist einer fremden Identitaet die Rolle zu, der eigenen nicht“ | Zuweisungsschranke aus `open-iam-access` mit Prozesskern, Wächter und Meldung an den Sollzustand über `Basiskomposition` |
  | `ProzessRechtePostgresTest` „die Verarbeitung beendet eine fremde Zuweisung, aber keine, die ein eigenes Verbot aufhebt“ | wie davor; Wächter der Komposition mit Rollen- und Personenquelle |
  | `ProzessRechtePostgresTest` „eine Erlaubnis mit dem Berechtigungsnamen der Rolle ist kein Verbot, die eigene Zuweisung endet“ | wie davor |
  | `ProzessTest` „die Nachricht von RoleAssignmentChanged v1 ist der DomainEvent in Huellform, Zuweisung und Entzug“ | `open-iam-access`, Engine und Prozesskern über `Basiskomposition` |
  | `AccessReadDurchstichTest` „Rollen aus Zuweisungssätzen prüfen das halboffene Intervall vor dem Arbeiter“ | Rollenquelle über die Komposition und PostgreSQL |
  | `AccessReadDurchstichTest` „Vormerkungen stammen aus den Access-Sätzen des Mandanten“ | Vormerkungsquelle über die Komposition und PostgreSQL |
  | `AccessReadDurchstichTest` „Owner-Paare bleiben bei mehrfacher Zuordnung eindeutig und Ruhen folgt dem Principal“ | `open-iam-identity` und `open-iam-access` über die Komposition |
  | `AccessSourcesContractDurchstichTest` „Verantwortungsquelle hält den ISO-01-Katalog in PostgreSQL“ | Quellen der Komposition gegen PostgreSQL |
  | `PrincipalIdentityDurchstichTest` „fachliche Personenanlage schreibt Objekt und Lifecycle einmalig“ | `open-iam-identity` mit Engine über `Basiskomposition` |
  | `PrincipalIdentityDurchstichTest` „direkte Organisationsanlage wird ohne Fachänderung erfasst“ | wie davor |
  | `PrincipalIdentityDurchstichTest` „führende Organisation legt Wurzel nach Berechtigung und mit einmaliger Revision an“ | wie davor |
  | `PrincipalIdentityDurchstichTest` „geführtes Attribut bleibt unverändert und die freie Änderung hält die Person des Principals fest“ | wie davor |
  | `PrincipalIdentityDurchstichTest` „Objektlesepfad verwendet die Zuordnung und erfasst Abweisungen am Mandanten“ | wie davor |
  | `PrincipalIdentityDurchstichTest` „Lesesicht bindet Typregistratur und listet die registrierte Relation“ | wie davor |
  | `PrincipalIdentityDurchstichTest` „anonymisierte Zeile unterscheidet Abweichung fehlendes Ziel und fehlenden Schlüssel“ | wie davor |
  | `NeuberechnungTest` „ein fehlerhaftes Paket wird abgewiesen, nichts wird gespeichert, die Abweisung steht in der Kette“ | Katalog und Engine in `Basiskomposition`: nach der Abweisung legt ein Objekt keinen Neuberechnungsauftrag an |
  | `NeuberechnungTest` „ohne Freigabe und mit fremden Schluesseln wird kein Paket aktiv, die Abweisungen stehen in der Kette“ | wie davor, dazu der Rechtezähler der Komposition |
  | `TenantAllowlistPostgresTest` „Mandanten gesperrt, geloescht und getrennt“ | `TenantAllowlist` mit `initialized::get`: nach `close()` ist `allowlistPort` `NOT_INITIALIZED` |
  | `TenantAllowlistPostgresTest` „Gemischter Altbeleg laedt nach Rotation mit operatorgebundenen Altschluesseln“ | Parameter `allowlist` als Altschlüssel des Katalogs |
  | `TenantModelPostgresTest` „ein defekter aktiver Inhalt liefert auditiertes FAILED und keine Modellabwesenheit“ | Ladeabweisung über den Objektport der `BlfModelComposition` mit ihrem Audit |
  | `TenantModelPostgresTest` „ein fremder gespeicherter Nachweis behaelt seinen Ladegrund im Audit“ | wie davor, dazu der Schemaport der Komposition |
  | `ModelRecalculationPostgresTest` „signiertes Modell mit Schreibrecht fuehrt rechtewirksame Eingabe nicht ohne Vorschau aus“ | Sperrfolge der SQL-Anweisungen der Abweisung (Rechtezähler `SHARED` vor dem Kettenkopf) über `BlfModelComposition` |
  | `ModelRecalculationPostgresTest` „fehlendes Modell und nachgewiesener Ladefehler haben getrennte Wiederholungswege“ | Rechtequelle der `BlfModelComposition` (`POLICY_UNAVAILABLE` ohne Modell) und ihr Audit |

- Ebenfalls aus `slice-395`, aus der Verifikation von `slice-404`: `blf_record_values` in
  `referenzanwendung/src/durchstich/resources/META-INF/open-iam/schema/durchstich-record-values.yaml` deklariert einen
  Index über `json` ohne `type: equality`, und `tenant_id` steht in allen sechs Tabellen ohne `max_length: 64`
  (`SPEC-256` Nr. 11). Kein Fall mit dieser Deklaration zog in eine Unit-Stufe; über die Deklaration entscheidet der
  Slice, der den Quellsatz überführt.

### Plan des Laufs (Implementer, 2026-12-12)

**Stufe der Fälle.** Jeder der 184 Fälle (`@Test`, `@TestFactory`, `@ParameterizedTest`) des Quellsatzes ist E2E
(Nr. 1 c)), keiner wechselt Quellsatz oder Projekt; deshalb entfällt die Tabelle „Fall → Ziel“. Der Quellsatz behält
den Namen `durchstich`: `SPEC-542` Anm. 10 Nr. 4 und Nr. 9 nennen ihn so, und eine Umbenennung machte jeden Fall
bilanzpflichtig, ohne dass sich seine Stufe ändert. Abgleich je Klasse mit der Inventur aus `slice-383` (Zahl „E“ dort,
Zuwachs mit Herkunft); Methoden gezählt auf dem Stand nach dem Merge von `main` (`e05e25732`), die Herkunft je Methode
gegen den Startstand `907164c25` der Inventur:

| Klasse | Fälle | E in `slice-383` | Zuwachs |
|---|---|---|---|
| `AccessReadDurchstichTest` | 3 | 0 | 3 aus `slice-395` |
| `AccessSourcesContractDurchstichTest` | 1 | 0 | 1 aus `slice-395` |
| `AustrittUeberAlleModuleTest` | 1 | — | neu mit `slice-400`, über alle Speicher der Komposition (E2E nach Nr. 7 der ADR) |
| `ModelRecalculationPostgresTest` | 8 | 6 | 2 aus `slice-395` |
| `NeuberechnungTest` | 11 | 9 | 2 aus `slice-395` |
| `PrincipalIdentityDurchstichTest` | 13 | 5 | 7 aus `slice-395`, 1 aus `slice-394` |
| `ProzessRechtePostgresTest` | 5 | 2 | 3 aus `slice-395` |
| `ProzessTest` | 17 | 15 | 1 aus `slice-395`, 1 aus `slice-403` |
| `RecalculationCatchupDurchstichTest` | 4 | 2 | 2 aus `slice-403` |
| `RecalculationStandUpgradePostgresTest` | 1 | 0 | 1 aus `slice-399` (E2E über Regelfreigabe, §3 dort) |
| `TenantAllowlistPostgresTest` | 6 | 4 | 2 aus `slice-395` |
| `TenantModelPostgresTest` | 10 | 7 | 2 aus `slice-395`, 1 aus `slice-385` |
| `TenantPolicyGraphDurchstichTest` | 5 | 4 | 1 aus `slice-385` |
| übrige 31 Klassen | 98 | 98 | — |

Summe 184 = 153 (E der Inventur) + 23 (`slice-395`) + 3 (`slice-403`) + 2 (`slice-385`) + 1 (`slice-394`) + 1
(`slice-399`) + 1 (`slice-400`). Jede andere Zeile der Inventur hat ihren Quellsatz mit dem dort genannten Slice
verlassen.

**Zuordnung zu den Targets.** `make keycloak-e2e-embedded` fährt die Fälle mit Tag `keycloak` (`KeycloakDurchstichTest`)
und `ganzer-weg` (`GanzerWegTest`), je mit eigener Testumgebung aus PostgreSQL und Keycloak wie bisher; damit geht
`make durchstich-ganzer-weg` darin auf. `make e2e-embedded` fährt alle übrigen gegen PostgreSQL.
`BetreibergebundenesKeycloakZielTest` bleibt dort: Es bindet ein Keycloak-Ziel mit dem Endpunkt `keycloak.invalid`
und prüft die Betreiberbindung der Komposition gegen PostgreSQL, kein Szenario gegen die Keycloak-Testinstanz. Die
Skripte behalten ihre Namen, also bleibt die Liste der Auslöser in Nr. 7 gleich.

**Messlauf (`make durchstich-abdeckung`, Nr. 6 der ADR).** Gegenstand: jede Integrationseinheit aus der Hülle von
`make test` (`build/stempel/integration/`), gefahren mit `tools/repo/integration-test.sh` ohne Stempel und ohne
Übernahme, dann `make e2e-embedded` und beide Läufe von `make keycloak-e2e-embedded`. Je Lauf eine Messdatei, weil
eine Messdatei ihre Klassen in Byte-Ordnung führt und zwei Läufe sich nicht anhängen lassen. Die Generator-Einheiten
führen keinen Code des Repos aus und sind kein Gegenstand.

**Deklaration von `blf_record_values`.** Sie bleibt unverändert. Kein Fall des Quellsatzes liest eine ihrer sechs
Tabellen; die Datei ist Quelle der eingefrorenen Kopie, die `DurchstichAltformTest` gegen das Fixture der
Persistenz hält ([ADR-0107](../../adr/0107-eingefrorene-schemastaende-als-ableitung-der-ddl-fixtures.md)). Eine
Änderung hier änderte den eingefrorenen Stand der Integrationseinheit der Persistenz, nicht eine Zusage der E2E. Der
Rest steht in §6.

**Zusagen und rot gesehene Gegenbeispiele (geplant).**

- `make e2e-embedded` fährt genau die Fälle ohne die Tags `keycloak` und `ganzer-weg`; Gegenprobe: ein Fall, der dort
  scheitert, macht das Target rot (Wegwerf-Arbeitsbaum, die Mutationen der Verdrahtung unten).
- Verdrahtung der Komposition, je Zeile der Tabelle aus `slice-403` eine Mutation in `Basiskomposition` gegen
  PostgreSQL in einem Wegwerf-Arbeitsbaum: die Frist aus `eventRetentionDays` verdoppelt an `RecalculationCatchup`;
  statt `eventCausesCleanupBatchSize` die Standard-Gruppengröße; `processQueries` mit einem Autorisierungsschritt aus
  den festen Grants statt dem der Komposition. Je Mutation wird der Fall der Zeile rot.
- `make keycloak-e2e-embedded` endet rot, wenn ein Fall des zweiten Laufs (`GanzerWegTest`) scheitert, nicht allein
  der erste.
- Messlauf: ohne `integrationTest` in den gemessenen Tasks endet `make durchstich-abdeckung` mit Exit 2 („keine
  Ausführungsdaten“) für die erste Integrationseinheit.

**Benannt statt gebaut:** kein E2E-Target außer den zwei; kein Bericht nach `SPEC-089`; keine Szenario-Kennungen.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-383`, `slice-384`, `slice-385` samt seinen Folge-Slices, `slice-387`,
`slice-388`, `slice-399` und jeder Folge-Slice aus `slice-383` für weitere Adapter liegen in `done/`; kein Slice, der
`referenzanwendung/` ändert, liegt in `in-progress/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Überführung und Nachzug der Träger passen nicht in einen Lauf;
  dann teilt der Planner die Überführung je Target, und der letzte Teil trägt die Träger und die vollständige
  Umstellung.
- `in-progress` → `open` (blockiert): Ein Fall im Quellsatz hat keine Stufe E2E, und sein Umzug ist nicht geschlossen;
  dann wartet der Slice auf dessen Slice.

**Ergebnis zu R-8 (Architect, 2026-12-12):** Option 1, eine Präzisierung der Spezifikation; keine Folge-ADR.

- Befund: Nr. 9 der Spezifikation verlangte für die vollständige Umstellung, dass `make help` jedes E2E-Target der
  Tabelle in Nr. 1 nennt, darunter `make e2e-distributed` und die Targets nicht gebauter Ziele. Das ist mehr, als
  [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) sagt. Ihr §Übergang verlangt, dass „die E2E-Targets
  der Spezifikation bestehen“, und Schritt 7 dort macht die Closure dieses Slice ohne weitere Komposition zur
  vollständigen Umstellung. Die Liste der Targets je Stufe führt nach §Folgen für die Spezifikation die
  Spezifikation. Verdikt nach dem Konflikt-Pfad: Die Entscheidung gilt, die Spezifikation hatte zu viel gesagt.
- Präzisierung in `SPEC-542` Anm. 10 Nr. 1: Ein E2E-Target besteht, sobald `make help` es nennt, und kommt dorthin
  mit seinem ersten Fall, nie ohne Fall. Ein Fall eines Szenarios mit eigenem Target läuft hinter diesem. Die
  Pflichtläufe der Closure (Nr. 6 b) und c), `SPEC-054`, `SPEC-088`) und der Messlauf nach `SPEC-540` fahren die
  bestehenden. Das Release fährt weiter jedes Target der Tabelle (Nr. 6 d)).
- Nr. 9: Die vollständige Umstellung verlangt, dass jeder Fall des Quellsatzes hinter einem bestehenden E2E-Target
  läuft und `make e2e-embedded` besteht. Heute ergibt das `make e2e-embedded` und `make keycloak-e2e-embedded`.
- Lastenheft unberührt:
  [LH-FA-22](../../../../spec/lastenheft.md#lh-fa-22--end-to-end-tests-für-die-kompositionen-des-nachweises) und
  [LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) binden das Release, nicht
  die Closure; dort blockiert ein fehlendes Target weiter.
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 5 gilt unverändert.
- Folge für diesen Slice: Die Träger verlieren die Übergangsregel. `make durchstich`, `make durchstich-keycloak` und
  `make durchstich-ganzer-weg` dürfen entfallen. Entfallen sie, nimmt der Diff ihre Zeile aus der Tabelle in Nr. 1
  und ihre Skripte aus Nr. 7 und nennt dort die Skripte der E2E-Targets; die Zeile in §3 „nur falls ein Target-Name
  abweicht“ deckt das.
- Option 2 verworfen: Die Übergangsregel bliebe bis nach der letzten Komposition und dem letzten Ziel. Das
  widerspricht Schritt 7 der ADR, und die Durchstich-Targets blieben ohne Grund Pflicht.
- Akzeptiertes Negativ: Ein Fall mit Sicherheitsbezug ohne Kennung nach `SPEC-050` läuft bis zum ersten Szenario von
  `make security-negative-test` hinter `make e2e-embedded`. Er fährt an denselben Auslösern; die Zuordnung zum
  Target hält das Review nach Nr. 1, der Rest folgt am Release. Ein eigener Träger lohnt nicht. Ebenso läuft ein Fall,
  dessen Szenario-Kennung zu einem Target der Tabelle gehört, das noch nicht besteht, hinter `make e2e-embedded`
  (Review F-1, Präzisierung in Nr. 1); Beispiel `TenantPolicyGraphDurchstichTest`, Teilbeleg zu `POL-E2E-*` hinter
  `make authz-e2e-embedded`. Der Slice, der jenes Target mit seinem ersten Fall in `make help` bringt, zieht ihn um.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, alle E2E-Targets enden mit Exit 0 auf dem Closure-Stand, und die
Closure-Notiz verankert Review und Verifikation. Mit dieser Closure gilt Nr. 4 der ADR ohne Übergang.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die E2E-Targets der Spezifikation versprechen mehr, als die Basiskomposition liefert (Bericht nach `SPEC-089`, beide
  Läufe); das gebaute Target trägt dann den Namen ohne die ganze Zusage.
- Ein Bruch der Verdrahtung aus einem Core-Slice fällt nach der Umstellung erst an der Welle-Closure oder an einem Slice
  mit Diff an der Komposition auf (ADR §Konsequenzen).
- Die Dauer der E2E-Targets wächst über die der drei Durchstiche, weil Fälle nicht mehr eine Komposition teilen.
- Die Deklaration in `durchstich-record-values.yaml` folgt `SPEC-256` Nr. 11 nicht (`tenant_id` ohne `max_length: 64`,
  Index über `json` ohne `type: equality`) und bleibt so (§3); keine E2E liest die Tabellen. Sie steht damit beim
  Re-Evaluierungs-Trigger von [ADR-0107](../../adr/0107-eingefrorene-schemastaende-als-ableitung-der-ddl-fixtures.md)
  wie die zwei Ressourcen im nächsten Punkt.
- Die Ressourcen `schema/recalculation-job-legacy.sql` und `schema/registry-text-v2.yaml` des Quellsatzes `durchstich`
  sind Quellen ganzer Kopien, die `DurchstichAltformTest` hält; die erste hat außer dieser Kopplung keinen Nutzer
  mehr (aus §6 von `slice-399`). Entfällt der Quellsatz, entfällt sie mit, und für die zweite trifft der
  Re-Evaluierungs-Trigger von [ADR-0107](../../adr/0107-eingefrorene-schemastaende-als-ableitung-der-ddl-fixtures.md).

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

- **Was hat funktioniert:** Der Quellsatz `durchstich` trägt allein E2E-Fälle, 44 Klassen mit 184 Fällen, und jeder
  läuft hinter einem bestehenden E2E-Target nach `SPEC-542` Anm. 10 Nr. 1: `make e2e-embedded` (171 Fälle gegen
  PostgreSQL), `make keycloak-e2e-embedded` (12 Fälle mit Tag `keycloak`, 1 Fall mit Tag `ganzer-weg`, je mit eigener
  Testumgebung). `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` sind entfallen, die
  Skripte behalten ihre Namen. Die Träger nach Nr. 4 der
  [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) gelten ohne Übergangsregel; `make durchstich-abdeckung`
  misst Integrationseinheiten und E2E-Targets nach Nr. 6. Die Zeile „Vollständige Umstellung“ steht auf `erfolgt`.
- **Abgleich mit der Inventur (DoD Nr. 1):** Die Tabelle „Plan des Laufs“ in §3 nennt je Klasse die Fälle, die Zahl
  „E“ aus `slice-383` und den Zuwachs mit Herkunft; Summe 184 = 153 (E der Inventur) + 23 (`slice-395`) + 3
  (`slice-403`) + 2 (`slice-385`) + 1 (`slice-394`) + 1 (`slice-399`) + 1 (`slice-400`). Die Verifikation hat die
  Zählung nachgezogen: Die 31 Klassen ohne Zuwachs tragen genau ihre Zahl „E“, jede Klasse mit anderer Stufe hat den
  Quellsatz verlassen. Der Merge von `main` (`c56121c15`) bringt allein Planungsdokumente von `slice-344` und
  `wave-011-testabdeckung` und keinen Fall in den Quellsatz; die JUnit-Berichte des Closure-Laufs zählen 171 + 12 + 1 =
  184 Fälle, 0 rot, 0 übersprungen.
- **Was ging anders als geplant:** `harness/sensors/contract-test.md` stand nicht in §3 und kam mit F-2 dazu. Die Pläne
  in `open/` bekamen nach F-3 und V-1 außer den Target-Namen auch die umschriebene Pflicht nachgezogen; §3 sagte „reiner
  Text“. Die Präzisierung zu R-8 und F-1 ging an den Architect, nicht an eine Folge-ADR.
- **Doku-Update:** `README.md`, `README.de.md`, `docs/developer/bauen-und-testen.md`,
  `docs/user/eigenen-adapter-schreiben.md`, `docs/referenzanwendung/`, die KDoc in `KeycloakTarget.kt`,
  `harness/README.md` §Sensors und alle Dateien unter `harness/sensors/`, die die Targets nennen; öffentlicher Vertrag
  sind die Namen der E2E-Targets in `make help`.
- **Review:** [Review](../../../reviews/2026-12-12-slice-389-review.md), nicht merge-blockierend. F-1 (MEDIUM,
  Zuordnungsregel in `SPEC-542` Anm. 10 Nr. 1 mit zwei Lesarten) vom Architect präzisiert, akzeptiertes Negativ in §4;
  F-2 (MEDIUM, zwei Sensor-Sätze nach dem alten Stand) behoben über alle Dateien unter `harness/sensors/` und §Sensors;
  F-3 (LOW, umschriebene Pflicht in Plänen und Anleitungen) behoben, Rest V-1; F-4 (LOW, Übergangssätze nach erfolgter
  Umstellung) und F-5 (LOW, Bindung der Zeile `make e2e-embedded`) behoben; I-1 bis I-4 angenommen, I-4 umgesetzt.
- **Verifikation:** [Verifikation](../../../reviews/2026-12-12-slice-389-verifikation.md), nichts blockiert; die
  Bedingung der vollständigen Umstellung ist erfüllt, V-AB fuhr `make durchstich-abdeckung` mit Exit 0.
  - V-1 (LOW, dieselbe Klasse wie F-3, zweites Auftreten): erledigt in dieser Closure über die ganze Klasse. `git grep`
    über `open/`, `next/`, die flachen `wave-*.md`, Roadmap, Carveouts, `docs/user`, `docs/developer`,
    `docs/referenzanwendung`, README, `harness/`, `.claude/` und `AGENTS.md` nach „Durchstiche“, „Durchstich-Targets“
    und den Nennungen von „Durchstich“ als Träger eines Nachweises. Nachgezogen, wo sie Pflichtlauf, Closure-Kriterium,
    Messgröße oder Träger eines Nachweises nennen: slice-279, slice-280 (DoD: Läufe nach Nr. 4 nennt die Closure);
    slice-333 bis slice-341, slice-345 bis slice-353 („die Läufe mit Testumgebung zählen nicht“, Diagnose von
    `make durchstich-abdeckung`; in slice-338 bis slice-341 und slice-347 bis slice-350 die Integrationseinheit als
    Träger der Semantik von PostgreSQL bzw. des Archivs, in slice-347 der Grund der Ausnahme nach Nr. 6, in slice-351
    und slice-352 die E2E-Targets); slice-342 (Testarten, Mutationsfrage, Out-of-Scope); `wave-011-testabdeckung.md`
    (Ziel, Closure-Kriterium, Trigger-Audit zu [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md));
    `wave-012-teststufen.md` §5. Stehen geblieben: Nennungen des Quellsatzes und seiner Fälle („PostgreSQL-Durchstich“
    als Ort eines Falls, „Durchstich-Tests“), Protokollzeilen in Roadmap und Carveouts, Namen im Register, der Bericht
    von `slice-327` als historischer Messwert, der Auslöser in §1 und die Übergangsnotiz zu `slice-397` und `slice-398`
    in §5 von `wave-012-teststufen.md`, die Abgrenzung auf `slice-328` in slice-342; slice-344 in `in-progress/` (N-5).
  - V-2 (LOW, `.claude/agents/verifier.md` gegen `SPEC-542` Anm. 10 Nr. 6 b) und Nr. 11): **weiter offen.** Gelebt
    wird: Die Pflichtläufe hält die Closure auf dem Stand, der nach `main` geht, nicht der Verifier. Träger ist der
    Architect-Durchgang in der Closure von `wave-012-teststufen` (Präzisierung von Nr. 6 b) und Nr. 11 auf die
    Closure), eingetragen in §3 der [Welle](../wave-012-teststufen.md#3-closure-trigger-welle-schließt).
  - V-3 (INFO): erledigt; `SPEC-513` Anm. 6 Nr. 8 und `SPEC-537` Anm. 8 Nr. 6 nennen den E2E-Lauf, reine
    Präzisierung ohne neue Zusage, Historie-Zeile ohne ADR und Slice.
  - N-1 bis N-4 und N-6: unten. N-5 (die DoD von slice-344 auf die E2E-Targets) bleibt bei der Closure von
    slice-344, dessen Zweig den Plan parallel ändert.
- **Belege mit Commit:** `main` (`c56121c15`) in `0036ce42f` gemergt, ohne Konflikt. Auf `0036ce42f`, nacheinander, vor
  jedem Lauf kein anderes `make e2e*`, `make integration-test*` oder `make durchstich-abdeckung`, mit Speicherdeckel:
  `make gates` Exit 0, 2 min 33 s (12G); `make e2e-embedded` Exit 0, 171 Fälle, 0 rot, 4 min 29 s;
  `make keycloak-e2e-embedded` Exit 0, 12 + 1 Fälle, 0 rot, 2 min 20 s; `make contract-test` Exit 0, 556 Fälle PASS,
  19 s; `make stempel-check` Exit 0, 26 s, es nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel,
  `make integration-test` war deshalb nicht verlangt (je 8G). Die E2E-Targets zusammen: 409 s (6 min 49 s). Das Aggregat
  mit lauter ungültigen Stempeln (Stempel der zwei Generator- und drei Integrationseinheiten entfernt, nach dem Lauf
  zurückgesetzt): `make integration-test` Exit 0, 5 Einheiten gelaufen PASS, 3 min 47 s (8G). Trigger von
  [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) „Aggregat mit lauter ungültigen Stempeln länger als alle
  E2E-Targets zusammen“: nicht eingetreten, 227 s gegen 409 s. Der Arbeitsbaum trug bei den Läufen allein die Dokumente
  dieses Commits, keinen Auslöser nach `SPEC-542` Anm. 10 Nr. 7. Die Stichprobe von `make gates` kippte ein Bit in
  `stempel/test-blf-testing-jdk21.abdeckung` (Klasse `MemoryProcessEngine`); behalten ist die committete Fassung.
  `make gates` auf dem Endstand im Commit danach.
- **Risiken aus §6:**
  - Die E2E-Targets versprechen mehr, als die Basiskomposition liefert: **weiter offen** — der Bericht nach `SPEC-089`
    trägt [slice-390](../in-progress/slice-390-e2e-bericht-und-abdeckungsmatrix-erzeugen.md), weitere Kompositionen
    `wave-007-kompositionen`; nach dem Ergebnis zu R-8 besteht ein Target erst mit seinem ersten Fall, das Release
    fährt jedes Target der Tabelle.
  - Ein Bruch der Verdrahtung aus einem Core-Slice fällt erst an der Welle-Closure auf: **weiter offen** — akzeptiert
    nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) §Konsequenzen; der Re-Evaluierungs-Trigger
    (zwei Brüche je Welle) wird im Trigger-Audit der Welle-Closure gemessen
    (`BEO-ALL/durchstich-nach-zusammenfuehrung-unbemerkt-rot`).
  - Die Dauer der E2E-Targets wächst über die der drei Durchstiche: **entfallen** — 409 s gegen 405 s der drei
    Durchstiche an der Closure von
    [slice-395](../done/slice-395-logik-der-referenzanwendung-aus-dem-durchstich-ziehen.md); die Fälle teilen sich
    weiter einen Lauf je Testumgebung.
  - Die Deklaration in `durchstich-record-values.yaml` folgt `SPEC-256` Nr. 11 nicht: **weiter offen** beim
    Re-Evaluierungs-Trigger von
    [ADR-0107](../../adr/0107-eingefrorene-schemastaende-als-ableitung-der-ddl-fixtures.md); keine E2E liest die
    Tabellen.
  - Die Ressourcen `schema/recalculation-job-legacy.sql` und `schema/registry-text-v2.yaml`: **weiter offen** beim
    Trigger von [ADR-0107](../../adr/0107-eingefrorene-schemastaende-als-ableitung-der-ddl-fixtures.md); der Quellsatz
    bleibt, also bleiben sie.
- **Lerneintrag (zwei benannte Lücken, ein Register-Eintrag über der Schwelle):**
  - Finding-Klassen aus Review und Verifikation: Zuordnungsregel mit zwei Lesarten (F-1) · Sensor-Satz beschreibt
    einen abgelösten Stand (F-2) · Abgelöste Pflicht in umschriebener Nennung (F-3, V-1) · Übergangsformulierung nach
    erfolgtem Übergang (F-4) · Bindung der Target-Zeile unvollständig (F-5) · Träger und Spezifikation nennen
    verschiedene Rollen für denselben Pflichtlauf (V-2) · Name des abgelösten Laufs in der Spezifikation (V-3).
  - „Abgelöste Pflicht in umschriebener Nennung“ trat in diesem Slice zweimal auf: Die Nacharbeit zu F-3 suchte nach
    dem, was das Review zitierte, nicht nach der Klasse, und ließ zwei Pläne und zwei Wellen stehen. Benannte Lücke:
    Wer ein Target oder einen Pflichtlauf ablöst, findet mit dem Target-Namen nur die wörtlichen Stellen; die
    umschriebenen (Pflichtlauf, Messgröße, Closure-Kriterium, Träger eines Nachweises) findet allein eine Suche nach
    dem Begriff über alle lebenden Pläne und Wellen. Kein Lauf prüft das; neuer Eintrag
    `BEO-ALL/abgeloeste-pflicht-in-umschriebener-nennung` (1×). Nicht verkörpert.
  - „Sensor-Satz nach dem alten Stand“ trat zum vierten Mal in dieser Welle auf (slice-402 F-2, slice-403 F-5,
    slice-395 F-1, hier F-2), obwohl `AGENTS.md` §4 die Regel seit slice-321 auf die Sensor-Beschreibung schärft. Die
    Regel griff in der Nacharbeit (ganze Klasse gelesen, kein weiterer Satz), nicht im Implementer-Lauf. Benannte
    Lücke wie in slice-395: Kein Lauf hält die Sätze einer Sensor-Beschreibung gegen die Targets und Fälle, die ein
    Slice ändert; die Entscheidung über einen Sensor gehört in den Lese-Schritt der Closure der Welle.
  - `BEO-ALL/abdeckungsbit-schwankt-mit-dem-timing` erreicht mit diesem Slice 3× und gehört in den Lese-Schritt der
    Closure von `wave-012-teststufen`.
- **Beobachtungs-Register:** Evidenz `slice-389` zu `BEO-ALL/target-zeile-hinter-dem-inhalt`
  ([Eintrag](../observations/BEO-ALL/target-zeile-hinter-dem-inhalt/observation.md)) für F-2; neuer Eintrag
  `BEO-ALL/abgeloeste-pflicht-in-umschriebener-nennung`
  ([Eintrag](../observations/BEO-ALL/abgeloeste-pflicht-in-umschriebener-nennung/observation.md)) für F-3 und V-1;
  Evidenz `slice-389` zu `BEO-ALL/abdeckungsbit-schwankt-mit-dem-timing`
  ([Eintrag](../observations/BEO-ALL/abdeckungsbit-schwankt-mit-dem-timing/observation.md)).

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
`BEO-ALL/durchstich-nach-zusammenfuehrung-unbemerkt-rot` (offen, 1×) — Nr. 4 b) und die Welle-Closure fangen es;
`BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger` (offen, 2×) — dritter Liefer-Punkt;
`BEO-ALL/verhalten-erst-im-ganzen-weg` (offen, 1×); `BEO-ALL/pflichtgate-ohne-stufe` (offen, 1×) — jedes E2E-Target hat
seine Stufe; verkörpert und zu beachten: `BEO-ALL/target-zeile-hinter-dem-inhalt`.

Alle berührten Sub-Areas GF.
